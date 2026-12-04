package io.github.roony11_1.kafka_admin_service.api.exception;

import org.apache.kafka.common.errors.TopicExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import reactor.core.publisher.Mono;

@RestControllerAdvice 
public class TopicExceptionHandler 
{
    @ExceptionHandler(TopicExistsException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleAlreadyExists(TopicExistsException exception)
    {
        final HttpStatus status = HttpStatus.CONFLICT;
        final ProblemDetail problem = ProblemDetail.forStatus(status);

        problem.setTitle("Resource already exists");
        problem.setDetail(exception.getMessage());

        return Mono.just(ResponseEntity.status(status).body(problem));
    }
}
