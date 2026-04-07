package com.daemonsoft.bmxrace.domain.model;

import java.util.UUID;

public record EventEntryId(UUID value) {
  public static EventEntryId of(UUID value) {
    return new EventEntryId(value);
  }

  public static EventEntryId generate() {
    return new EventEntryId(UUID.randomUUID());
  }
}
