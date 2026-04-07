package com.daemonsoft.bmxrace.infrastructure.persistence.adapter;

import com.daemonsoft.bmxrace.domain.model.Rider;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.domain.port.RiderRepository;
import com.daemonsoft.bmxrace.infrastructure.persistence.entity.RiderEntity;
import com.daemonsoft.bmxrace.infrastructure.persistence.repository.SpringDataRiderRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class R2dbcRiderRepository implements RiderRepository {

  private final SpringDataRiderRepository delegate;

  public R2dbcRiderRepository(SpringDataRiderRepository delegate) {
    this.delegate = delegate;
  }

  @Override
  public Mono<Rider> findById(RiderId id) {
    return delegate.findById(id.value()).map(this::toDomain);
  }

  @Override
  public Flux<Rider> findAll() {
    return delegate.findAll().map(this::toDomain);
  }

  @Override
  public Mono<Rider> save(Rider rider) {
    return delegate.save(toEntity(rider)).map(this::toDomain);
  }

  @Override
  public Mono<Void> deleteById(RiderId id) {
    return delegate.deleteById(id.value());
  }

  // ── Mapping ───────────────────────────────────────────────────────────────

  private Rider toDomain(RiderEntity e) {
    return new Rider(RiderId.of(e.getId()), e.getName(), e.getRaceNumber(), e.getTeam());
  }

  private RiderEntity toEntity(Rider d) {
    return new RiderEntity(d.id().value(), d.name(), d.raceNumber(), d.team());
  }
}
