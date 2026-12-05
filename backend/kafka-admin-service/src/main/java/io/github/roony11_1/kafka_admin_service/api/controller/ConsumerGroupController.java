package io.github.roony11_1.kafka_admin_service.api.controller;

import java.util.List;
import java.util.function.Function;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.kafka_admin_service.api.dto.response.ConsumerGroupDescriptionResponse;
import io.github.roony11_1.kafka_admin_service.api.dto.response.ConsumerGroupOffsetResponse;
import io.github.roony11_1.kafka_admin_service.api.dto.response.ConsumerGroupResponse;
import io.github.roony11_1.kafka_admin_service.api.dto.response.GroupMemberResponse;
import io.github.roony11_1.kafka_admin_service.core.application.service.ConsumerGroupService;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroup;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupDescription;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.ConsumerGroupOffset;
import io.github.roony11_1.kafka_admin_service.core.domain.models.consumers.GroupMember;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/kafka/admin/consumer-groups")
@RequiredArgsConstructor
public class ConsumerGroupController
{
    private final ConsumerGroupService consumerGroupService;

    private final Function<ConsumerGroup, ConsumerGroupResponse> consumerGroupResponseMapper = consumerGroup ->
        new ConsumerGroupResponse(consumerGroup.getGroupId(), consumerGroup.getState());

    private final Function<GroupMember, GroupMemberResponse> groupMemberResponseMapper = member ->
        new GroupMemberResponse(member.getMemberId(), member.getClientId(), member.getClientHost());

    private final Function<ConsumerGroupDescription, ConsumerGroupDescriptionResponse> consumerGroupDescriptionResponseMapper = description ->
        new ConsumerGroupDescriptionResponse(
            consumerGroupResponseMapper.apply(description.getConsumerGroup()),
            description.getCoordinator(),
            description.getMembers().stream()
                .map(groupMemberResponseMapper::apply)
                .toList());

    private final Function<ConsumerGroupOffset, ConsumerGroupOffsetResponse> consumerGroupOffsetResponseMapper = offset ->
        new ConsumerGroupOffsetResponse(offset.getTopic(), offset.getPartition(), offset.getOffset(), offset.getMetadata());

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<List<ConsumerGroupResponse>>> listConsumerGroups()
    {
        return consumerGroupService.findAll()
            .map(consumerGroups -> consumerGroups.stream()
                .map(consumerGroupResponseMapper::apply)
                .toList())
            .map(ResponseEntity::ok);
    }

    @GetMapping("/{groupId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<ConsumerGroupResponse>> findById(@PathVariable String groupId)
    {
        return consumerGroupService.findById(groupId)
            .map(consumerGroupResponseMapper::apply)
            .map(ResponseEntity::ok);
    }

    @GetMapping("/{groupId}/description")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<ConsumerGroupDescriptionResponse>> describeConsumerGroup(@PathVariable String groupId)
    {
        return consumerGroupService.describe(groupId)
            .map(consumerGroupDescriptionResponseMapper::apply)
            .map(ResponseEntity::ok);
    }

    @GetMapping("/{groupId}/offsets")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<List<ConsumerGroupOffsetResponse>>> listConsumerGroupOffsets(@PathVariable String groupId)
    {
        return consumerGroupService.findOffsets(groupId)
            .map(offsets -> offsets.stream()
                .map(consumerGroupOffsetResponseMapper::apply)
                .toList())
            .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{groupId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<Void>> deleteConsumerGroup(@PathVariable String groupId)
    {
        return consumerGroupService.delete(groupId)
            .thenReturn(ResponseEntity.noContent().build());
    }
}
