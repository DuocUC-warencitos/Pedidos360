package io.github.roony11_1.kafka_admin_service.core.domain.models.topics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
 
@Getter 
@Builder 
@AllArgsConstructor 
public class Topic 
{
    private final String name;
    private int partitions;
    private int replicationFactor;

    public void aumentarParticiones(int partitions)
    {
        if (partitions <= 0)
            throw new IllegalArgumentException("Additional partitions must be greater than zero");
        
        this.partitions += partitions;
    }
}
