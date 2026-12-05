package io.github.roony11_1.kafka_admin_service.api.dto.response;

public record ConsumerGroupOffsetResponse(
    String topic,
    int partition,
    long offset,
    String metadata)
{

}
