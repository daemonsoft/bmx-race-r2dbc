package com.daemonsoft.bmxrace.application;

import com.daemonsoft.bmxrace.domain.model.Event;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.port.EventRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EventService {

  private final EventRepository eventRepository;

  public EventService(EventRepository eventRepository) {
    this.eventRepository = eventRepository;
  }

  public Flux<Event> listAll() {
    return eventRepository.findAll();
  }

  public Mono<Event> findById(EventId id) {
    return eventRepository.findById(id)
        .switchIfEmpty(Mono.error(new EventNotFoundException(id)));
  }

  public Mono<Event> create(Event event) {
    return eventRepository.save(event);
  }

  public Mono<Void> delete(EventId id) {
    return eventRepository.deleteById(id);
  }

  public static class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(EventId id) {
      super("Event not found: " + id.value());
    }
  }
}
