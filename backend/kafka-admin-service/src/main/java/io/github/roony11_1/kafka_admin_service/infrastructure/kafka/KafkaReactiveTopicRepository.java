package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewPartitions;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.Node;
import org.springframework.stereotype.Repository;

import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Partition;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Topic;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.TopicDescription;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveTopicRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor 
public class KafkaReactiveTopicRepository implements IReactiveTopicRepository
{
    private final AdminClient kafkaAdminClient;

    @Override
    public Mono<List<Topic>> findAll()
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.listTopics()
            .names()
            .toCompletionStage())
            .flatMap(this::describeTopics);
    }

    @Override
    public Mono<Topic> save(Topic topic) 
    {
        final String name = topic.getName();
        final int partitions = topic.getPartitions();
        final short replicationFactor = (short) topic.getReplicationFactor();

        return existsByName(name)
            .flatMap(exists -> 
            {
                if (exists)
                    return update(topic);

                return create(name, partitions, replicationFactor);
            })
            .then(findByName(name));
    }

    @Override
    public Mono<Topic> create(String name, int partitions, short replicationFactor)
    {
        final NewTopic topic = new NewTopic(name, partitions, replicationFactor);

        return Mono.fromCompletionStage(() -> kafkaAdminClient.createTopics(Set.of(topic))
            .all()
            .toCompletionStage())
            .thenReturn(new Topic(name, partitions, replicationFactor));
    }

    @Override
    public Mono<Void> delete(String name)
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.deleteTopics(Set.of(name))
            .all()
            .toCompletionStage());
    }

    @Override
    public Mono<TopicDescription> describe(String name)
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.describeTopics(Set.of(name))
            .allTopicNames()
            .toCompletionStage())
            .map(descriptions -> descriptions.get(name))
            .map(this::toTopicDescription);
    }

    @Override
    public Mono<Boolean> existsByName(String name)
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.listTopics()
            .names()
            .toCompletionStage())
            .map(names -> names.contains(name));
    }

    @Override
    public Mono<Topic> findByName(String name)
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.describeTopics(Set.of(name))
            .allTopicNames()
            .toCompletionStage())
            .map(descriptions -> descriptions.get(name))
            .map(this::toTopic);
    }

    @Override
    public Mono<Topic> update(Topic topic)
    {
        return findByName(topic.getName())
            .flatMap(currentTopic ->
            {
                if (topic.getPartitions() < currentTopic.getPartitions())
                    return Mono.error(new IllegalArgumentException("Kafka does not allow reducing partitions"));

                if (topic.getPartitions() == currentTopic.getPartitions())
                    return Mono.just(currentTopic);

                return Mono.fromCompletionStage(() -> kafkaAdminClient.createPartitions(
                    Map.of(topic.getName(), NewPartitions.increaseTo(topic.getPartitions()))).all().toCompletionStage())
                .then(findByName(topic.getName()));
            });
    }

    private TopicDescription toTopicDescription(org.apache.kafka.clients.admin.TopicDescription description)
    {
        List<Partition> partitions = description.partitions().stream()
            .map(partition -> new Partition(
                partition.partition(),
                partition.leader().id(),
                partition.replicas().stream()
                    .map(Node::id)
                    .toList(),
                partition.isr().stream()
                    .map(Node::id)
                    .toList()))
            .toList();

        return new TopicDescription(toTopic(description), description.isInternal(), partitions);
    }

    private Mono<List<Topic>> describeTopics(Set<String> names)
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.describeTopics(names)
            .allTopicNames()
            .toCompletionStage())
            .map(descriptions -> descriptions.values().stream()
                .map(this::toTopic)
                .toList());
    }

    private Topic toTopic(org.apache.kafka.clients.admin.TopicDescription description)
    {
        final int partitions = description.partitions().size();

        final int replicationFactor = description.partitions().isEmpty() ? 
            0 : description.partitions().getFirst().replicas().size();

        return Topic.builder()
            .name(description.name())
            .partitions(partitions)
            .replicationFactor(replicationFactor)
            .build();
    }
}
