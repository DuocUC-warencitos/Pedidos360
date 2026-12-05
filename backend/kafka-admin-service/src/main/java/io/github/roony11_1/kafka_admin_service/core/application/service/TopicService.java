package io.github.roony11_1.kafka_admin_service.core.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Topic;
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

    public Mono<Topic> createTopic(String name, Integer partitions, Integer replicationFactor)
    {
        final int partitionValue = partitions != null ? 
            partitions : kafkaProperties.admin().defaults().partitions();

        final short replicationFactorValue = replicationFactor != null ? 
            replicationFactor.shortValue() : kafkaProperties.admin().defaults().replicationFactor();

        return topicReactiveRepository.create(name, partitionValue, replicationFactorValue);
    }

    public Mono<Void> deleteTopic(String name)
    {
        return topicReactiveRepository.delete(name);
    }
}