package com.daemonsoft.bmxrace.domain.port;

import com.daemonsoft.bmxrace.domain.model.Rider;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RiderRepository {
  Mono<Rider> findById(RiderId id);

  Flux<Rider> findAll();

  Mono<Rider> save(Rider rider);

  Mono<Void> deleteById(RiderId id);
}
