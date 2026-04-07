package com.daemonsoft.bmxrace.infrastructure.web;

import com.daemonsoft.bmxrace.application.EventService;
import com.daemonsoft.bmxrace.application.RiderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(RiderService.RiderNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public Mono<Map<String, String>> handleRiderNotFound(RiderService.RiderNotFoundException ex) {
    return Mono.just(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(EventService.EventNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public Mono<Map<String, String>> handleEventNotFound(EventService.EventNotFoundException ex) {
    return Mono.just(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Mono<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
    return Mono.just(Map.of("error", ex.getMessage()));
  }
}
