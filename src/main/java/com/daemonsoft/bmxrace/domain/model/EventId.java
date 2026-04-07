package com.daemonsoft.bmxrace.domain.model;

import java.util.UUID;

public record EventId(UUID value) {
  public static EventId of(UUID value) {
    return new EventId(value);
  }

  public static EventId generate() {
    return new EventId(UUID.randomUUID());
  }
}
