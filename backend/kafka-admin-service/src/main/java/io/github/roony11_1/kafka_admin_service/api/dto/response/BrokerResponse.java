package io.github.roony11_1.kafka_admin_service.api.dto.response;

public record BrokerResponse(
    int id,
    String host,
    int port,
    String rack)
{

}
