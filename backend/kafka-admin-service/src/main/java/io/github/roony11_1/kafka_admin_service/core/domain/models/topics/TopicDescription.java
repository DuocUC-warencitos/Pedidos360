package io.github.roony11_1.kafka_admin_service.core.domain.models.topics;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor 
@AllArgsConstructor 
@Data 
@Builder 
public class TopicDescription
{
    private Topic topic;
    private boolean internal;
    private List<Partition> partitions;
}