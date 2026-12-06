package io.github.roony11_1.kafka_admin_service.infrastructure.kafka;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.apache.kafka.common.Node;
import org.springframework.stereotype.Repository;

import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Broker;
import io.github.roony11_1.kafka_admin_service.core.domain.models.cluster.Cluster;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveClusterRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository 
@RequiredArgsConstructor 
public class KafkaReactiveClusterRepository implements IReactiveClusterRepository
{
    private final AdminClient kafkAdminClient;

    private final Function<Collection<Node>, List<Broker>> mapBrokers = nodes ->
        nodes.stream()
            .map(node -> new Broker(
                node.id(),
                node.host(),
                node.port(),
                node.rack()
            ))
            .toList();

    @Override
    public Mono<List<Broker>> findBrokers()
    {
        return Mono.fromCompletionStage(() -> kafkAdminClient.describeCluster()
                .nodes()
                .toCompletionStage())
            .map(mapBrokers);
    }


    @Override
    public Mono<Cluster> describeCluster()
    {
        return Mono.defer(() ->
        {
            final DescribeClusterResult result = kafkAdminClient.describeCluster();

            return Mono.zip(
                    Mono.fromCompletionStage(() -> result.clusterId().toCompletionStage()),
                    Mono.fromCompletionStage(() -> result.controller().toCompletionStage()),
                    Mono.fromCompletionStage(() -> result.nodes().toCompletionStage()))
                .map(tuple -> Cluster.builder()
                    .id(tuple.getT1())
                    .controller(String.valueOf(tuple.getT2().id()))
                    .brokers(mapBrokers.apply(tuple.getT3()))
                    .build());
        });
    }

    @Override
    public Mono<Broker> findBrokerById(int id)
    {
        return Mono.fromCompletionStage(() -> kafkAdminClient.describeCluster()
                .nodes()
                .toCompletionStage())
            .map(mapBrokers)
            .flatMapMany(Flux::fromIterable)
            .filter(broker -> broker.getId() == id)
            .next();
    }
}
