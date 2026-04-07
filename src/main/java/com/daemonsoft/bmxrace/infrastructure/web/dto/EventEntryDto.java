package com.daemonsoft.bmxrace.infrastructure.web.dto;

import com.daemonsoft.bmxrace.domain.model.EventEntry;
import com.daemonsoft.bmxrace.domain.model.EventEntryId;
import com.daemonsoft.bmxrace.domain.model.EventId;
import com.daemonsoft.bmxrace.domain.model.RiderId;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EventEntryDto(
    UUID id,
    UUID eventId,
    UUID riderId,
    String motoName,
    int gridPosition,
    int finishPosition,
    int positionsGained
) {
  public static EventEntryDto fromDomain(EventEntry e) {
    return new EventEntryDto(
        e.id().value(),
        e.eventId().value(),
        e.riderId().value(),
        e.motoName(),
        e.gridPosition(),
        e.finishPosition(),
        e.positionsGained());
  }

  public record CreateRequest(
      @NotNull UUID eventId,
      @NotNull UUID riderId,
      @NotBlank String motoName,
      @Min(1) int gridPosition,
      @Min(1) int finishPosition
  ) {
    public EventEntry toDomain() {
      return new EventEntry(
          EventEntryId.generate(),
          EventId.of(eventId),
          RiderId.of(riderId),
          motoName,
          gridPosition,
          finishPosition);
    }
  }
}
