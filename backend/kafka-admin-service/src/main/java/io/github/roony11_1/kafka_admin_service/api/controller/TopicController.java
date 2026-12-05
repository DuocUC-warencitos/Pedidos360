package io.github.roony11_1.kafka_admin_service.api.controller;

import java.util.List;
import java.util.function.Function;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.kafka_admin_service.api.dto.request.TopicRequest;
import io.github.roony11_1.kafka_admin_service.api.dto.response.PartitionResponse;
import io.github.roony11_1.kafka_admin_service.api.dto.response.TopicDescriptionResponse;
import io.github.roony11_1.kafka_admin_service.api.dto.response.TopicResponse;
import io.github.roony11_1.kafka_admin_service.core.application.service.TopicService;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Topic;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.TopicDescription;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/kafka/admin/topics")
@RequiredArgsConstructor 
public class TopicController 
{
    private final TopicService topicService;

    private final Function<Topic, TopicResponse> topicResponseMapper = topic -> 
        new TopicResponse(topic.getName(), topic.getPartitions(), topic.getReplicationFactor());

    private final Function<TopicDescription, TopicDescriptionResponse> topicDescriptionResponseMapper = description ->
    {
        List<PartitionResponse> partitions = description.getPartitions().stream()
            .map(partition -> new PartitionResponse(
                partition.getPartition(),
                partition.getLeader(),
                partition.getReplicas(),
                partition.getIsr()))
            .toList();

        return new TopicDescriptionResponse(
            topicResponseMapper.apply(description.getTopic()),
            description.isInternal(),
            partitions
        );
    };

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<List<TopicResponse>>> listTopics()
    {
        return topicService.listTopics()
            .map(topics -> topics.stream()
                .map(topicResponseMapper::apply)
                .toList())
            .map(ResponseEntity::ok);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<TopicResponse>> createTopic(@RequestBody  TopicRequest request)
    {
        return topicService.createTopic(new Topic(request.name(), request.partitions(), request.replicationFactor()))
            .map(topicResponseMapper::apply)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @DeleteMapping("/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<Void>> deleteTopic(@PathVariable String name)
    {
        return topicService.deleteTopic(name)
            .thenReturn(ResponseEntity.noContent().build());
    }

    @GetMapping("/{name}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<TopicResponse>> findByName(@PathVariable String name)
    {
        return topicService.findByName(name)
            .map(topicResponseMapper::apply)
            .map(ResponseEntity::ok);
    }

    @RequestMapping(value = "/{name}", method = RequestMethod.HEAD)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<Void>> existsByName(@PathVariable String name)
    {
        return topicService.existsTopic(name)
            .map(exists -> exists ? 
                ResponseEntity.ok().<Void>build() : ResponseEntity.notFound().build());
    }

    @GetMapping("/{name}/description")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public Mono<ResponseEntity<TopicDescriptionResponse>> describeTopic(@PathVariable String name)
    {
        return topicService.describeTopic(name)
            .map(topicDescriptionResponseMapper::apply)
            .map(ResponseEntity::ok);
    }
}
