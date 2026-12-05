package io.github.roony11_1.kafka_admin_service.api.exception;

import org.apache.kafka.common.errors.TopicExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.roony11_1.kafka_admin_service.core.domain.models.exception.TopicNotFoundException;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class TopicExceptionHandler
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

    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleBadRequest(IllegalArgumentException exception)
    {
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid request", exception.getMessage());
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