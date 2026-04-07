package com.daemonsoft.bmxrace.infrastructure.persistence.projection;

import java.util.UUID;

/**
 * R2DBC projection row for the top-winners query.
 * Column aliases in the SQL must match these field names exactly.
 */
public record TopWinnerRow(
    UUID riderId,
    Long sumOfPositions,
    Integer racesCount
) {
}
