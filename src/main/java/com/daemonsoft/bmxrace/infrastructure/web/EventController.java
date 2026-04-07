package com.daemonsoft.bmxrace.infrastructure.web;

import com.daemonsoft.bmxrace.application.EventService;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.infrastructure.web.dto.EventDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * GET    /events          → list all events
 * GET    /events/{id}     → get one event
 * POST   /events          → create an event
 * DELETE /events/{id}     → remove an event
 */
@RestController
@RequestMapping("/events")
public class EventController {

  private final EventService eventService;

  public EventController(EventService eventService) {
    this.eventService = eventService;
  }

  @GetMapping
  public Flux<EventDto> listAll() {
    return eventService.listAll().map(EventDto::fromDomain);
  }

  @GetMapping("/{id}")
  public Mono<EventDto> getById(@PathVariable UUID id) {
    return eventService.findById(EventId.of(id)).map(EventDto::fromDomain);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<EventDto> create(@Valid @RequestBody EventDto.CreateRequest request) {
    return eventService.create(request.toDomain()).map(EventDto::fromDomain);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public Mono<Void> delete(@PathVariable UUID id) {
    return eventService.delete(EventId.of(id));
  }
}
