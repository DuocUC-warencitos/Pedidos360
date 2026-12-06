package io.github.roony11_1.kafka_admin_service.api.dto.response;

import java.util.List;

public record PartitionResponse(
    int partition,
    int leader,
    List<Integer> replicas,
    List<Integer> isr) 
{

}
