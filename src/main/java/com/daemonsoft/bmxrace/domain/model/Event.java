package com.daemonsoft.bmxrace.domain.model;

/**
 * Aggregate root: an event like "BMX European Cup Round 1".
 */
public final class Event {

  private final EventId id;
  private final String name;
  private final String location;

  public Event(EventId id, String name, String location) {
    if (name == null || name.isBlank()) throw new IllegalArgumentException("Event name must not be blank");
    this.id = id;
    this.name = name;
    this.location = location;
  }

  public EventId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public String location() {
    return location;
  }
}
