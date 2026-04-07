package com.daemonsoft.bmxrace.infrastructure.web.dto;

import com.daemonsoft.bmxrace.domain.model.Rider;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record RiderDto(
    UUID id,
    String name,
    int raceNumber,
    String team
) {
  public static RiderDto fromDomain(Rider r) {
    return new RiderDto(r.id().value(), r.name(), r.raceNumber(), r.team());
  }

  public record CreateRequest(
      @NotBlank String name,
      @Min(1) int raceNumber,
      String team
  ) {
    public Rider toDomain() {
      return new Rider(RiderId.generate(), name, raceNumber, team);
    }
  }
}
