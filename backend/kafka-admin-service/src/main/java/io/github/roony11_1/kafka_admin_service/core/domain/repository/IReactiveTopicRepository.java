package io.github.roony11_1.kafka_admin_service.core.domain.repository;

import java.util.List;

import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Topic;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.TopicDescription;
import reactor.core.publisher.Mono;

public interface IReactiveTopicRepository 
{
    Mono<List<Topic>> findAll();
    Mono<Topic> findByName(String name);
    Mono<Boolean> existsByName(String name);
    Mono<TopicDescription> describe(String name);
    Mono<Topic> save(Topic topic);
    Mono<Topic> create(String name, int partitions, short replicationFactor);
    Mono<Void> delete(String name);
    Mono<Topic> update(Topic topic);
}
