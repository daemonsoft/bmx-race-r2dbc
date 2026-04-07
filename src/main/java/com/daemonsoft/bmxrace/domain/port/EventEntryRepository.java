package com.daemonsoft.bmxrace.domain.port;

import com.daemonsoft.bmxrace.domain.model.EventEntry;
import com.daemonsoft.bmxrace.domain.model.EventEntryId;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.domain.readmodel.RiderConsistencyStanding;
import com.daemonsoft.bmxrace.domain.readmodel.TopWinnerStanding;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * Repository PORT — defined in the domain layer.
 * The infrastructure layer provides the R2DBC implementation.
 * No Spring or SQL types leak into this interface.
 */
public interface EventEntryRepository {

  Mono<EventEntry> findById(EventEntryId id);

  Flux<EventEntry> findByEvent(EventId eventId);

  Flux<EventEntry> findByRider(RiderId riderId);

  Mono<EventEntry> save(EventEntry entry);

  Mono<Void> deleteById(EventEntryId id);

  /**
   * Top N riders across all events, ranked by sum of finish positions.
   * Lower sum = better overall performance (e.g. 1st+1st = 2 beats 1st+2nd = 3).
   */
  Flux<TopWinnerStanding> findTopWinners(int limit);

  /**
   * Riders with at least {@code minRaces} entries across the given events,
   * ordered by average finish position ascending (most consistent first).
   */
  Flux<RiderConsistencyStanding> findConsistentRiders(Set<EventId> eventIds, int minRaces);
}
