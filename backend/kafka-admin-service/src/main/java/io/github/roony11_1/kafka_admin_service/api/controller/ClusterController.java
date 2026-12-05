package io.github.roony11_1.kafka_admin_service.api.controller;

import java.util.List;
import java.util.function.Function;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.kafka_admin_service.api.dto.response.BrokerResponse;
import io.github.roony11_1.kafka_admin_service.api.dto.response.ClusterResponse;
import io.github.roony11_1.kafka_admin_service.core.application.service.ClusterService;
import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Broker;
import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Cluster;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/kafka/admin/cluster")
@RequiredArgsConstructor
public class ClusterController
{
    private final ClusterService clusterService;

    private final Function<Broker, BrokerResponse> brokerResponseMapper = broker ->
        new BrokerResponse(broker.getId(), broker.getHost(), broker.getPort(), broker.getRack());

    private final Function<Cluster, ClusterResponse> clusterResponseMapper = cluster ->
        new ClusterResponse(
            cluster.getId(),
            cluster.getController(),
            cluster.getBrokers().stream()
                .map(brokerResponseMapper::apply)
                .toList());

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<ClusterResponse>> describeCluster()
    {
        return clusterService.describeCluster()
            .map(clusterResponseMapper::apply)
            .map(ResponseEntity::ok);
    }

    @GetMapping("/brokers")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<List<BrokerResponse>>> findBrokers()
    {
        return clusterService.findBrokers()
            .map(brokers -> brokers.stream()
                .map(brokerResponseMapper::apply)
                .toList())
            .map(ResponseEntity::ok);
    }

    @GetMapping("/brokers/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<BrokerResponse>> findBroker(@PathVariable int id)
    {
        return clusterService.findBroker(id)
            .map(brokerResponseMapper::apply)
            .map(ResponseEntity::ok);
    }
}
