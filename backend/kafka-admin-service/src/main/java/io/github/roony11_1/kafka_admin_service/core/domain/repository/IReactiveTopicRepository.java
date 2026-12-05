package io.github.roony11_1.kafka_admin_service.core.domain.repository;

import java.util.List;

import io.github.roony11_1.kafka_admin_service.core.domain.models.Topic;
import reactor.core.publisher.Mono;

public interface IReactiveTopicRepository 
{
    Mono<List<Topic>> findAll();
    Mono<Topic> create(String name);
}
