package com.daemonsoft.bmxrace.application;

import com.daemonsoft.bmxrace.domain.model.EventEntry;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.domain.port.EventEntryRepository;
import com.daemonsoft.bmxrace.domain.readmodel.RiderConsistencyStanding;
import com.daemonsoft.bmxrace.domain.readmodel.TopWinnerStanding;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * Application service: orchestrates domain and calls repository ports.
 * No R2DBC, no SQL — only domain types and port interfaces.
 */
@Service
public class EventStatisticsService {

  private final EventEntryRepository eventEntryRepository;

  public EventStatisticsService(EventEntryRepository eventEntryRepository) {
    this.eventEntryRepository = eventEntryRepository;
  }

  /**
   * Top N riders overall, ranked by sum of finish positions (lower = better).
   */
  public Flux<TopWinnerStanding> topWinners(int limit) {
    int cap = Math.min(limit, 100);
    return eventEntryRepository.findTopWinners(cap);
  }

  /**
   * Most consistent riders across the given set of events.
   *
   * @param eventIds events to include
   * @param minRaces minimum races a rider must have entered to be considered
   */
  public Flux<RiderConsistencyStanding> consistentRiders(Set<EventId> eventIds, int minRaces) {
    return eventEntryRepository.findConsistentRiders(eventIds, minRaces);
  }

  /**
   * All results for a single event.
   */
  public Flux<EventEntry> entriesForEvent(EventId eventId) {
    return eventEntryRepository.findByEvent(eventId);
  }

  /**
   * All results for a single rider.
   */
  public Flux<EventEntry> entriesForRider(RiderId riderId) {
    return eventEntryRepository.findByRider(riderId);
  }

  /**
   * Record a new race entry.
   */
  public Mono<EventEntry> createEntry(EventEntry entry) {
    return eventEntryRepository.save(entry);
  }
}
