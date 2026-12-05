package io.github.roony11_1.kafka_admin_service.core.domain.models.exception;

public class TopicNotFoundException extends RuntimeException
{
    public TopicNotFoundException(String message)
    {
        super(message);
    }
}