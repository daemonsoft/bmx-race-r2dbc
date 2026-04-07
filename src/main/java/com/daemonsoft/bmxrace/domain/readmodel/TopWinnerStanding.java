package com.daemonsoft.bmxrace.domain.readmodel;

import com.daemonsoft.bmxrace.domain.model.RiderId;

/**
 * Read model / projection: a rider's overall standings entry.
 * Lower sumOfPositions = better performance.
 */
public record TopWinnerStanding(
    RiderId riderId,
    long sumOfPositions,
    int racesCount
) {
}
