package com.daemonsoft.bmxrace.infrastructure.persistence.projection;

import java.util.UUID;

/**
 * R2DBC projection row for the rider-consistency query.
 * Column aliases in the SQL must match these field names exactly.
 */
public record RiderConsistencyRow(
    UUID riderId,
    Double averageFinish,
    Integer racesCount
) {
}
