package com.daemonsoft.bmxrace.infrastructure.web.dto;

import com.daemonsoft.bmxrace.domain.readmodel.RiderConsistencyStanding;

import java.util.UUID;

public record RiderConsistencyDto(
    UUID riderId,
    double averageFinish,
    int racesCount
) {
  public static RiderConsistencyDto fromDomain(RiderConsistencyStanding s) {
    return new RiderConsistencyDto(
        s.riderId().value(),
        s.averageFinish(),
        s.racesCount());
  }
}
