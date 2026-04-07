package com.daemonsoft.bmxrace.infrastructure.web.dto;

import com.daemonsoft.bmxrace.domain.model.Event;
import com.daemonsoft.bmxrace.domain.model.EventId;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record EventDto(
    UUID id,
    String name,
    String location
) {
  public static EventDto fromDomain(Event e) {
    return new EventDto(e.id().value(), e.name(), e.location());
  }

  public record CreateRequest(
      @NotBlank String name,
      String location
  ) {
    public Event toDomain() {
      return new Event(EventId.generate(), name, location);
    }
  }
}
