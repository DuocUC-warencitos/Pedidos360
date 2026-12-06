package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kafka")
public record KafkaProperties(
    String bootstrapServers)
{
}
