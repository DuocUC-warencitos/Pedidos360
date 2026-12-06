package io.github.roony11_1.kafka_admin_service.core.domain.repository;

import java.util.List;

import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroup;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupDescription;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupOffset;
import reactor.core.publisher.Mono;

public interface IReactiveConsumerGroupRepository
{
    Mono<List<ConsumerGroup>> findAll();

    Mono<ConsumerGroup> findById(String groupId);

    Mono<ConsumerGroupDescription> describe(String groupId);

    Mono<List<ConsumerGroupOffset>> findOffsets(String groupId);

    Mono<Void> delete(String groupId);
}