package io.github.roony11_1.kafka_admin_service.api.dto.request;

public record TopicRequest(
    String name, 
    Integer partitions,
    Integer replicationFactor)
{
}
