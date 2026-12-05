package io.github.roony11_1.kafka_admin_service.core.domain.models.cluster;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Broker
{
    private int id;
    private String host;
    private int port;
    private String rack;
}