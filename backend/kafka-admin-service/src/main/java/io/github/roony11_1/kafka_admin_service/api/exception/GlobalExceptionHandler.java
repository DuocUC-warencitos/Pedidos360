package io.github.roony11_1.kafka_admin_service.api.exception;

import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.GroupIdNotFoundException;
import org.apache.kafka.common.errors.GroupNotEmptyException;
import org.apache.kafka.common.errors.InvalidConfigurationException;
import org.apache.kafka.common.errors.InvalidPartitionsException;
import org.apache.kafka.common.errors.InvalidReplicationFactorException;
import org.apache.kafka.common.errors.InvalidRequestException;
import org.apache.kafka.common.errors.InvalidTopicException;
import org.apache.kafka.common.errors.TopicExistsException;
import org.apache.kafka.common.errors.UnknownMemberIdException;
import org.apache.kafka.common.errors.UnknownTopicOrPartitionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.roony11_1.kafka_admin_service.core.domain.models.exception.TopicNotFoundException;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(TopicExistsException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleAlreadyExists(TopicExistsException exception)
    {
        return buildProblem(HttpStatus.CONFLICT, "Resource already exists", exception.getMessage());
    }

    @ExceptionHandler(TopicNotFoundException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleNotFound(TopicNotFoundException exception)
    {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource not found", exception.getMessage());
    }

    @ExceptionHandler({UnknownTopicOrPartitionException.class, GroupIdNotFoundException.class, UnknownMemberIdException.class})
    public Mono<ResponseEntity<ProblemDetail>> handleKafkaNotFound(KafkaException exception)
    {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource not found", exception.getMessage());
    }

    @ExceptionHandler(GroupNotEmptyException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleGroupNotEmpty(GroupNotEmptyException exception)
    {
        return buildProblem(HttpStatus.CONFLICT, "Resource in use", exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleBadRequest(IllegalArgumentException exception)
    {
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleNullPointer(NullPointerException exception)
    {
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage());
    }

    @ExceptionHandler({InvalidTopicException.class, InvalidPartitionsException.class, InvalidReplicationFactorException.class,
        InvalidConfigurationException.class, InvalidRequestException.class})
    public Mono<ResponseEntity<ProblemDetail>> handleInvalidKafkaRequest(KafkaException exception)
    {
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage());
    }

    @ExceptionHandler(KafkaException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleKafka(KafkaException exception)
    {
        return buildProblem(HttpStatus.BAD_GATEWAY, "Kafka error", exception.getMessage());
    }

    private Mono<ResponseEntity<ProblemDetail>> buildProblem(
        HttpStatus status,
        String title,
        String detail)
    {
        final ProblemDetail problem = ProblemDetail.forStatus(status);

        problem.setTitle(title);
        problem.setDetail(detail);

        return Mono.just(ResponseEntity.status(status).body(problem));
    }
}
