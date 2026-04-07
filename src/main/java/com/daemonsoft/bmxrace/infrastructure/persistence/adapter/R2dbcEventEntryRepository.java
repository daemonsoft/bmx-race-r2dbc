package com.daemonsoft.bmxrace.infrastructure.persistence.adapter;

import com.daemonsoft.bmxrace.domain.model.EventEntry;
import com.daemonsoft.bmxrace.domain.model.EventEntryId;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.domain.port.EventEntryRepository;
import com.daemonsoft.bmxrace.domain.readmodel.RiderConsistencyStanding;
import com.daemonsoft.bmxrace.domain.readmodel.TopWinnerStanding;
import com.daemonsoft.bmxrace.infrastructure.persistence.entity.EventEntryEntity;
import com.daemonsoft.bmxrace.infrastructure.persistence.repository.SpringDataEventEntryRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.UUID;

/**
 * R2DBC adapter implementing the domain EventEntryRepository port.
 * All SQL and mapping concerns stay here — the domain never sees them.
 */
@Component
public class R2dbcEventEntryRepository implements EventEntryRepository {

  private final SpringDataEventEntryRepository delegate;

  public R2dbcEventEntryRepository(SpringDataEventEntryRepository delegate) {
    this.delegate = delegate;
  }

  @Override
  public Mono<EventEntry> findById(EventEntryId id) {
    return delegate.findById(id.value()).map(this::toDomain);
  }

  @Override
  public Flux<EventEntry> findByEvent(EventId eventId) {
    return delegate.findByEventId(eventId.value()).map(this::toDomain);
  }

  @Override
  public Flux<EventEntry> findByRider(RiderId riderId) {
    return delegate.findByRiderId(riderId.value()).map(this::toDomain);
  }

  @Override
  public Mono<EventEntry> save(EventEntry entry) {
    return delegate.save(toEntity(entry)).map(this::toDomain);
  }

  @Override
  public Mono<Void> deleteById(EventEntryId id) {
    return delegate.deleteById(id.value());
  }

  @Override
  public Flux<TopWinnerStanding> findTopWinners(int limit) {
    return delegate.findTopWinnersBySumOfPositions(limit)
        .map(row -> new TopWinnerStanding(
            RiderId.of(row.riderId()),
            row.sumOfPositions(),
            row.racesCount()));
  }

  @Override
  public Flux<RiderConsistencyStanding> findConsistentRiders(Set<EventId> eventIds, int minRaces) {
    UUID[] ids = eventIds.stream()
        .map(EventId::value)
        .toArray(UUID[]::new);
    return delegate.findConsistentRiders(ids, minRaces)
        .map(row -> new RiderConsistencyStanding(
            RiderId.of(row.riderId()),
            row.averageFinish(),
            row.racesCount()));
  }

  // ── Mapping ───────────────────────────────────────────────────────────────

  private EventEntry toDomain(EventEntryEntity e) {
    return new EventEntry(
        EventEntryId.of(e.getId()),
        EventId.of(e.getEventId()),
        RiderId.of(e.getRiderId()),
        e.getMotoName(),
        e.getGridPosition(),
        e.getFinishPosition());
  }

  private EventEntryEntity toEntity(EventEntry d) {
    var e = new EventEntryEntity();
    e.setId(d.id().value());
    e.setEventId(d.eventId().value());
    e.setRiderId(d.riderId().value());
    e.setMotoName(d.motoName());
    e.setGridPosition(d.gridPosition());
    e.setFinishPosition(d.finishPosition());
    return e;
  }
}
