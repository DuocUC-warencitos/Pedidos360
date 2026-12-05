package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import java.util.List;
import java.util.Set;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.stereotype.Repository;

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
    public Mono<TopicDescription> describe(String name) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Mono<Topic> findByName(String name) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Mono<Topic> update(String name) {
        // TODO Auto-generated method stub
        return null;
    }

    private Mono<List<Topic>> describeTopics(Set<String> names)
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.describeTopics(names)
            .allTopicNames()
            .toCompletionStage())
            .map(descriptions -> descriptions.values().stream()
                .map(description -> new Topic(
                    description.name(),
                    description.partitions().size(),
                    description.partitions().getFirst().replicas().size()
                ))
                .toList());
    }
}
