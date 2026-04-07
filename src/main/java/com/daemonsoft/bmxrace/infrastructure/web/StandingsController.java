package com.daemonsoft.bmxrace.infrastructure.web;

import com.daemonsoft.bmxrace.application.EventStatisticsService;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.infrastructure.web.dto.RiderConsistencyDto;
import com.daemonsoft.bmxrace.infrastructure.web.dto.TopWinnerStandingDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * GET /standings?limit=10               → top riders by sum of finish positions
 * GET /standings/consistency?events=id1,id2&minRaces=2  → most consistent riders
 */
@RestController
@RequestMapping("/standings")
public class StandingsController {

  private final EventStatisticsService service;

  public StandingsController(EventStatisticsService service) {
    this.service = service;
  }

  @GetMapping
  public Flux<TopWinnerStandingDto> getTopWinners(
      @RequestParam(defaultValue = "10") int limit) {
    return service.topWinners(limit)
        .map(TopWinnerStandingDto::fromDomain);
  }

  @GetMapping("/consistency")
  public Flux<RiderConsistencyDto> getConsistency(
      @RequestParam Set<UUID> events,
      @RequestParam(defaultValue = "2") int minRaces) {
    Set<EventId> eventIds = events.stream()
        .map(EventId::of)
        .collect(Collectors.toSet());
    return service.consistentRiders(eventIds, minRaces)
        .map(RiderConsistencyDto::fromDomain);
  }
}
