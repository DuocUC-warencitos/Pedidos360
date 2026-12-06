package io.github.roony11_1.kafka_admin_service.core.domain.models.consumers;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ConsumerGroupDescription
{
    private ConsumerGroup consumerGroup;
    private String coordinator;
    private List<GroupMember> members;
}