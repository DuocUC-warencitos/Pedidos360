package io.github.roony11_1.kafka_admin_service.api.controller;

import java.util.List;
import java.util.function.Function;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.kafka_admin_service.api.dto.request.TopicRequest;
import io.github.roony11_1.kafka_admin_service.api.dto.response.TopicResponse;
import io.github.roony11_1.kafka_admin_service.core.application.service.TopicService;
import io.github.roony11_1.kafka_admin_service.core.domain.models.topics.Topic;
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

    @GetMapping
    public Mono<ResponseEntity<List<TopicResponse>>> listTopics()
    {
        return topicService.listTopics()
            .map(topics -> topics.stream()
                .map(topicResponseMapper::apply)
                .toList())
            .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<TopicResponse>> crearTopic(@RequestBody  TopicRequest request)
    {
        return topicService.createTopic(request.name(), request.partitions(), request.replicationFactor())
            .map(topicResponseMapper::apply)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @DeleteMapping("/{name}")
    public Mono<ResponseEntity<Void>> deleteTopic(@PathVariable String name)
    {
        return topicService.deleteTopic(name)
            .map(response -> ResponseEntity.noContent().build());
    }
}
