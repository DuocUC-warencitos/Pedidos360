package io.github.roony11_1.kafka_admin_service.api.dto.response;

import java.util.List;

public record TopicDescriptionResponse(
    TopicResponse topic,
    boolean internal,
    List<PartitionResponse> partitions) 
{

}
