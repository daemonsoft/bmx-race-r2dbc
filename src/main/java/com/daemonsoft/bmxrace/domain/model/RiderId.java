package com.daemonsoft.bmxrace.domain.model;

import java.util.UUID;

public record RiderId(UUID value) {
  public static RiderId of(UUID value) {
    return new RiderId(value);
  }

  public static RiderId generate() {
    return new RiderId(UUID.randomUUID());
  }
}
