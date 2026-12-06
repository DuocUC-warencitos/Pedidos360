package io.github.roony11_1.kafka_admin_service.core.domain.models.cluster;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Cluster
{
    private String id;
    private String controller;
    private List<Broker> brokers;
}