package com.daemonsoft.bmxrace.domain.port;

import com.daemonsoft.bmxrace.domain.model.Event;
import com.daemonsoft.bmxrace.domain.model.EventId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventRepository {
  Mono<Event> findById(EventId id);

  Flux<Event> findAll();

  Mono<Event> save(Event event);

  Mono<Void> deleteById(EventId id);
}
