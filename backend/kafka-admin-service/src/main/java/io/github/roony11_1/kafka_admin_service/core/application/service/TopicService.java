package io.github.roony11_1.kafka_admin_service.core.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import io.github.roony11_1.kafka_admin_service.core.domain.models.Topic;
import io.github.roony11_1.kafka_admin_service.core.domain.repository.IReactiveTopicRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service 
@RequiredArgsConstructor 
public class TopicService 
{
    private final IReactiveTopicRepository topicReactiveRepository;

    public Mono<List<Topic>> listTopics()
    {
        return topicReactiveRepository.findAll();
    }

    public Mono<Topic> createTopic(String name)
    {
        return topicReactiveRepository.create(name);
    }
}