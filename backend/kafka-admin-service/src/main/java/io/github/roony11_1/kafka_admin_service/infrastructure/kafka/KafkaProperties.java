package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kafka")
public record KafkaProperties(
    String bootstrapServers,
    Admin admin)
{
    public record Admin(Defaults defaults)
    {
    }

    public record Defaults(
        int partitions,
        short replicationFactor,
        int minInsyncReplicas)
    {
    }
}