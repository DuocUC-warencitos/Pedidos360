package io.github.roony11_1.kafka_admin_service.api.dto.response;

public record TopicResponse(
    String name,
    int partitions,
    int replicationFactor)
{
    
}
