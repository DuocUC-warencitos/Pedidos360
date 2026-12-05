package io.github.roony11_1.kafka_admin_service.core.domain.repository;

import java.util.List;

import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Broker;
import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Cluster;
import reactor.core.publisher.Mono;

public interface IReactiveClusterRepository
{
    Mono<Cluster> describeCluster();

    Mono<List<Broker>> findBrokers();

    Mono<Broker> findBrokerById(int id);
}