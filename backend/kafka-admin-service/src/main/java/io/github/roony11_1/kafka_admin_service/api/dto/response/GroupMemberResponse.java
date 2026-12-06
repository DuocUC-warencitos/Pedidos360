package io.github.roony11_1.kafka_admin_service.api.dto.response;

public record GroupMemberResponse(
    String memberId,
    String clientId,
    String clientHost)
{

}
