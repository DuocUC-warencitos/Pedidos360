package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import java.util.List;
import java.util.Set;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.stereotype.Repository;

import io.github.roony11_1.kafka_admin_service.core.domain.models.Topic;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveTopicRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor 
public class KafkaReactiveTopicRepository implements IReactiveTopicRepository
{
    private final AdminClient kafkaAdminClient;
    private final KafkaProperties kafkaProperties;

    @Override
    public Mono<List<Topic>> findAll()
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.listTopics()
            .names()
            .toCompletionStage())
            .flatMap(this::describeTopics);
    }

    @Override
    public Mono<Topic> create(String name)
    {
        final short replicationFactor = kafkaProperties.admin().defaults().replicationFactor();
        final int partitions = kafkaProperties.admin().defaults().partitions();

        final NewTopic topic = new NewTopic(name, partitions, replicationFactor);

        return Mono.fromCompletionStage(() -> kafkaAdminClient.createTopics(Set.of(topic))
            .all()
            .toCompletionStage())
            .thenReturn(new Topic(name, partitions, replicationFactor));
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
