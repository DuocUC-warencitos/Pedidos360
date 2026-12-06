package io.github.roony11_1.kafka_admin_service.core.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroup;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupDescription;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupOffset;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveConsumerGroupRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class ConsumerGroupService 
{
    private final IReactiveConsumerGroupRepository consumerGroupRepository;

    public Mono<List<ConsumerGroup>> findAll()
    {
        return consumerGroupRepository.findAll();
    }

    public Mono<ConsumerGroup> findById(String groupId)
    {
        return consumerGroupRepository.findById(groupId);
    }

    public Mono<ConsumerGroupDescription> describe(String groupId)
    {
        return consumerGroupRepository.describe(groupId);
    }

    public Mono<List<ConsumerGroupOffset>> findOffsets(String groupId)
    {
        return consumerGroupRepository.findOffsets(groupId);
    }

    public Mono<Void> delete(String groupId)
    {
        return consumerGroupRepository.delete(groupId);
    }
}
