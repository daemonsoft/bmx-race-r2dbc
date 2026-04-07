package com.daemonsoft.bmxrace.infrastructure.web;

import com.daemonsoft.bmxrace.application.RiderService;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import com.daemonsoft.bmxrace.infrastructure.web.dto.RiderDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * GET    /riders          → list all riders
 * GET    /riders/{id}     → get one rider
 * POST   /riders          → create a rider
 * DELETE /riders/{id}     → remove a rider
 */
@RestController
@RequestMapping("/riders")
public class RiderController {

  private final RiderService riderService;

  public RiderController(RiderService riderService) {
    this.riderService = riderService;
  }

  @GetMapping
  public Flux<RiderDto> listAll() {
    return riderService.listAll().map(RiderDto::fromDomain);
  }

  @GetMapping("/{id}")
  public Mono<RiderDto> getById(@PathVariable UUID id) {
    return riderService.findById(RiderId.of(id)).map(RiderDto::fromDomain);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<RiderDto> create(@Valid @RequestBody RiderDto.CreateRequest request) {
    return riderService.create(request.toDomain()).map(RiderDto::fromDomain);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public Mono<Void> delete(@PathVariable UUID id) {
    return riderService.delete(RiderId.of(id));
  }
}
