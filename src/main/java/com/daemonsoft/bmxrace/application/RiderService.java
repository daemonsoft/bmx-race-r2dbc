package com.daemonsoft.bmxrace.application;

import com.daemonsoft.bmxrace.domain.model.Rider;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.domain.port.RiderRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class RiderService {

  private final RiderRepository riderRepository;

  public RiderService(RiderRepository riderRepository) {
    this.riderRepository = riderRepository;
  }

  public Flux<Rider> listAll() {
    return riderRepository.findAll();
  }

  public Mono<Rider> findById(RiderId id) {
    return riderRepository.findById(id)
        .switchIfEmpty(Mono.error(new RiderNotFoundException(id)));
  }

  public Mono<Rider> create(Rider rider) {
    return riderRepository.save(rider);
  }

  public Mono<Void> delete(RiderId id) {
    return riderRepository.deleteById(id);
  }

  public static class RiderNotFoundException extends RuntimeException {
    public RiderNotFoundException(RiderId id) {
      super("Rider not found: " + id.value());
    }
  }
}
