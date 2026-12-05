package io.github.roony11_1.kafka_admin_service.core.application.service;

import java.util.List;

import org.apache.kafka.common.errors.TopicExistsException;
import org.springframework.stereotype.Service;

import io.github.roony11_1.kafka_admin_service.core.domain.models.exception.TopicNotFoundException;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Topic;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.TopicDescription;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveTopicRepository;
import io.github.roony11_1.kafka_admin_service.infrastructure.kafka.KafkaProperties;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class TopicService 
{
    private final IReactiveTopicRepository topicReactiveRepository;
    private final KafkaProperties kafkaProperties;

    public Mono<List<Topic>> listTopics()
    {
        return topicReactiveRepository.findAll();
    }

    public Mono<Topic> createTopic(Topic topic)
    {
        final int partitionValue = topic.getPartitions() > 0 ? 
            topic.getPartitions() : kafkaProperties.admin().defaults().partitions();

        final int replicationFactorValue = topic.getReplicationFactor() > 0 ? 
            topic.getReplicationFactor() : kafkaProperties.admin().defaults().replicationFactor();

        final Topic configuredTopic = new Topic(
            topic.getName(),
            partitionValue,
            replicationFactorValue
        );

        return topicReactiveRepository.existsByName(topic.getName())
            .flatMap(exists ->
            {
                if (exists)
                    return Mono.error(new TopicExistsException("Topic already exists: " + topic.getName()));

                return topicReactiveRepository.save(configuredTopic);
            });
    }

    // NO LO USARE HASTA VER QUE HACER CON EL NO ES IDEMPOTENTE MMM NOSE
    public Mono<Topic> updateTopic(Topic topic)
    {
        return topicReactiveRepository.existsByName(topic.getName())
            .flatMap(exists ->
            {
                if (!exists)
                    return Mono.error(new TopicNotFoundException("Topic not found: " + topic.getName()));

                return topicReactiveRepository.update(topic);
            });
    }

    public Mono<Void> deleteTopic(String name)
    {
        return topicReactiveRepository.delete(name);
    }

    public Mono<Topic> findByName(String name)
    {
        return topicReactiveRepository.findByName(name);
    }

    public Mono<Boolean> existsTopic(String name)
    {
        return topicReactiveRepository.existsByName(name);
    }

    public Mono<TopicDescription> describeTopic(String name)
    {
        return topicReactiveRepository.describe(name);
    }
}