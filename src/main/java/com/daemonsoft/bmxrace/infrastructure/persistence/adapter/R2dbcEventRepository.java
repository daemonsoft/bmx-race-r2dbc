package com.daemonsoft.bmxrace.infrastructure.persistence.adapter;

import com.daemonsoft.bmxrace.domain.model.Event;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.port.EventRepository;
import com.daemonsoft.bmxrace.infrastructure.persistence.entity.EventEntity;
import com.daemonsoft.bmxrace.infrastructure.persistence.repository.SpringDataEventRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class R2dbcEventRepository implements EventRepository {

  private final SpringDataEventRepository delegate;

  public R2dbcEventRepository(SpringDataEventRepository delegate) {
    this.delegate = delegate;
  }

  @Override
  public Mono<Event> findById(EventId id) {
    return delegate.findById(id.value()).map(this::toDomain);
  }

  @Override
  public Flux<Event> findAll() {
    return delegate.findAll().map(this::toDomain);
  }

  @Override
  public Mono<Event> save(Event event) {
    return delegate.save(toEntity(event)).map(this::toDomain);
  }

  @Override
  public Mono<Void> deleteById(EventId id) {
    return delegate.deleteById(id.value());
  }

  // ── Mapping ───────────────────────────────────────────────────────────────

  private Event toDomain(EventEntity e) {
    return new Event(EventId.of(e.getId()), e.getName(), e.getLocation());
  }

  private EventEntity toEntity(Event d) {
    return new EventEntity(d.id().value(), d.name(), d.location());
  }
}
