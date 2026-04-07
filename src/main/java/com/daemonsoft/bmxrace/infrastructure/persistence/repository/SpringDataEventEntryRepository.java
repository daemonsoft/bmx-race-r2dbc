package com.daemonsoft.bmxrace.infrastructure.persistence.repository;

import com.daemonsoft.bmxrace.infrastructure.persistence.entity.EventEntryEntity;
import com.daemonsoft.bmxrace.infrastructure.persistence.projection.RiderConsistencyRow;
import com.daemonsoft.bmxrace.infrastructure.persistence.projection.TopWinnerRow;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface SpringDataEventEntryRepository extends ReactiveCrudRepository<EventEntryEntity, UUID> {

  Flux<EventEntryEntity> findByEventId(UUID eventId);

  Flux<EventEntryEntity> findByRiderId(UUID riderId);

  /**
   * Top N riders overall, ranked by the SUM of their finish positions across all
   * events.
   * Lower sum = better (1st+1st = 2 beats 1st+2nd = 3).
   */
  @Query("""
      SELECT   rider_id                      AS riderId,
               SUM(finish_position)          AS sumOfPositions,
               COUNT(*)                      AS racesCount
      FROM     event_entries
      GROUP BY rider_id
      ORDER BY sumOfPositions ASC
      LIMIT    :limit
      """)
  Flux<TopWinnerRow> findTopWinnersBySumOfPositions(int limit);

  /**
   * Riders that competed in at least {@code minRaces} of the supplied events,
   * ordered by their average finish position (most consistent first).
   */
  @Query("""
      SELECT   rider_id                     AS riderId,
               AVG(finish_position)         AS averageFinish,
               COUNT(*)                     AS racesCount
      FROM     event_entries
      WHERE    event_id = ANY(:eventIds)
      GROUP BY rider_id
      HAVING   COUNT(*) >= :minRaces
      ORDER BY averageFinish ASC
      """)
  Flux<RiderConsistencyRow> findConsistentRiders(UUID[] eventIds, int minRaces);
}
