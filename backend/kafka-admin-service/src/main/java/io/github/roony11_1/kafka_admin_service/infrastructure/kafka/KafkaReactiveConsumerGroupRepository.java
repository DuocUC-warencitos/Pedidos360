package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import java.util.List;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListGroupsOptions;
import org.springframework.stereotype.Repository;

import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroup;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupDescription;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupOffset;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.GroupMember;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveConsumerGroupRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository 
@RequiredArgsConstructor 
public class KafkaReactiveConsumerGroupRepository implements IReactiveConsumerGroupRepository
{
    private final AdminClient kafkaAdminClient;

    @Override
    public Mono<List<ConsumerGroup>> findAll()
    {
        return Mono.fromCompletionStage(kafkaAdminClient.listGroups(ListGroupsOptions.forConsumerGroups()).all().toCompletionStage())
            .map(groups -> groups.stream()
                .map(group -> ConsumerGroup.builder()
                    .groupId(group.groupId())
                    .state(group.groupState().map(Enum::name).orElse(null))
                    .build())
                .toList());
    }

    @Override
    public Mono<ConsumerGroup> findById(String groupId)
    {
        return findAll()
            .flatMapMany(Flux::fromIterable)
            .filter(group -> group.getGroupId().equals(groupId))
            .next();
    }

    @Override
    public Mono<ConsumerGroupDescription> describe(String groupId)
    {
        return Mono.fromCompletionStage(
            kafkaAdminClient.describeConsumerGroups(List.of(groupId))
                .describedGroups()
                .get(groupId)
                .toCompletionStage()
        )
        .map(description -> ConsumerGroupDescription.builder()
            .consumerGroup(ConsumerGroup.builder()
                .groupId(description.groupId())
                .state(description.groupState().name())
                .build())
            .coordinator(String.valueOf(description.coordinator().id()))
            .members(description.members().stream()
                .map(member -> GroupMember.builder()
                    .memberId(member.consumerId())
                    .clientId(member.clientId())
                    .clientHost(member.host())
                    .build())
                .toList())
            .build());
    }

    @Override
    public Mono<List<ConsumerGroupOffset>> findOffsets(String groupId)
    {
        return Mono.fromCompletionStage(kafkaAdminClient.listConsumerGroupOffsets(groupId)
                .partitionsToOffsetAndMetadata()
                .toCompletionStage())
        .map(offsets -> offsets.entrySet().stream()
            .map(entry -> ConsumerGroupOffset.builder()
                .topic(entry.getKey().topic())
                .partition(entry.getKey().partition())
                .offset(entry.getValue().offset())
                .metadata(entry.getValue().metadata())
                .build())
            .toList());
    }

    @Override
    public Mono<Void> delete(String groupId)
    {
        return Mono.fromCompletionStage(kafkaAdminClient.deleteConsumerGroups(List.of(groupId))
            .all()
            .toCompletionStage());
    }
}
