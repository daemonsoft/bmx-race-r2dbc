package com.daemonsoft.bmxrace.domain.readmodel;

import com.daemonsoft.bmxrace.domain.model.RiderId;

/**
 * Read model: rider consistency stats over a set of events.
 * Lower averageFinish = more consistent/better performer.
 */
public record RiderConsistencyStanding(
    RiderId riderId,
    double averageFinish,
    int racesCount
) {
}
