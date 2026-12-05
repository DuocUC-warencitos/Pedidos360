package io.github.roony11_1.kafka_admin_service.core.domain.models.topics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor 
@Data 
@Builder 
@AllArgsConstructor 
public class Topic 
{
    private String name;
    private int partitions;
    private int replicationFactor;
}
