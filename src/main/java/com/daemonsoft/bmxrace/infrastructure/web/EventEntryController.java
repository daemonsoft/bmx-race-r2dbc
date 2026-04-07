package com.daemonsoft.bmxrace.infrastructure.web;

import com.daemonsoft.bmxrace.application.EventStatisticsService;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.infrastructure.web.dto.EventEntryDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
public class EventEntryController {

  private final EventStatisticsService service;

  public EventEntryController(EventStatisticsService service) {
    this.service = service;
  }

  /**
   * GET /events/{eventId}/entries → all entries for a specific event.
   */
  @GetMapping("/events/{eventId}/entries")
  public Flux<EventEntryDto> getEntriesByEvent(@PathVariable UUID eventId) {
    return service.entriesForEvent(EventId.of(eventId))
        .map(EventEntryDto::fromDomain);
  }

  /**
   * GET /riders/{riderId}/entries → all entries for a specific rider across events.
   */
  @GetMapping("/riders/{riderId}/entries")
  public Flux<EventEntryDto> getEntriesByRider(@PathVariable UUID riderId) {
    return service.entriesForRider(RiderId.of(riderId))
        .map(EventEntryDto::fromDomain);
  }

  /**
   * POST /entries → record a new race entry.
   */
  @PostMapping("/entries")
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<EventEntryDto> create(@Valid @RequestBody EventEntryDto.CreateRequest request) {
    return service.createEntry(request.toDomain())
        .map(EventEntryDto::fromDomain);
  }
}
