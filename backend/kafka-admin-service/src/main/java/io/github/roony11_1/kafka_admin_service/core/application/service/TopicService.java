package io.github.roony11_1.kafka_admin_service.core.application.service;

import java.util.List;
import java.util.Set;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.stereotype.Service;

import io.github.roony11_1.kafka_admin_service.core.domain.models.Topic;
import io.github.roony11_1.kafka_admin_service.infrastructure.kafka.KafkaProperties;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class TopicService 
{
    private final AdminClient kafkaAdminClient;
    private final KafkaProperties kafkaProperties;

    public Mono<List<Topic>> listTopics()
    {   
        return getTopicNames()
            .flatMap(this::getTopics);
    }

    public Mono<Topic> createTopic(String name)
    {
        final short replicationFactor = kafkaProperties.admin().defaults().replicationFactor();
        final int partitions = kafkaProperties.admin().defaults().partitions();

        final NewTopic topic = new NewTopic(name, partitions, replicationFactor);

        return Mono.fromCompletionStage(() -> kafkaAdminClient.createTopics(Set.of(topic))
            .all()
            .toCompletionStage())
            .thenReturn(new Topic(name, partitions, replicationFactor));
    }

    private Mono<Set<String>> getTopicNames()
    {
        return Mono.fromCompletionStage(() -> kafkaAdminClient.listTopics()
            .names()
            .toCompletionStage());
    }

    private Mono<List<Topic>> getTopics(Set<String> names)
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