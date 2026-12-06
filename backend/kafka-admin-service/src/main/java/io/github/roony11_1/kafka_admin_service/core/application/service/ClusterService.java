package io.github.roony11_1.kafka_admin_service.core.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Broker;
import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Cluster;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveClusterRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class ClusterService 
{
    private final IReactiveClusterRepository clusterRepository;

    public Mono<List<Broker>> findBrokers()
    {
        return clusterRepository.findBrokers();
    }

    public Mono<Broker> findBroker(int id)
    {
        return clusterRepository.findBrokerById(id);
    }

    public Mono<Cluster> describeCluster()
    {
        return clusterRepository.describeCluster();
    }
}