package io.github.roony11_1.kafka_admin_service.core.domain.models.consumers;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class GroupMember
{
    private String memberId;
    private String clientId;
    private String clientHost;
}