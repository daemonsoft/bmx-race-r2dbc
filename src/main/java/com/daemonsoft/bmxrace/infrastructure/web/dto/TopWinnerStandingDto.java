package com.daemonsoft.bmxrace.infrastructure.web.dto;

import com.daemonsoft.bmxrace.domain.readmodel.TopWinnerStanding;

import java.util.UUID;

public record TopWinnerStandingDto(
    UUID riderId,
    long sumOfPositions,
    int racesCount
) {
  public static TopWinnerStandingDto fromDomain(TopWinnerStanding s) {
    return new TopWinnerStandingDto(
        s.riderId().value(),
        s.sumOfPositions(),
        s.racesCount());
  }
}
