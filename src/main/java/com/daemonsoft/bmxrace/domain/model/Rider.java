package com.daemonsoft.bmxrace.domain.model;

/**
 * Aggregate: a BMX rider with a race number and team affiliation.
 */
public final class Rider {

  private final RiderId id;
  private final String name;
  private final int raceNumber;
  private final String team;

  public Rider(RiderId id, String name, int raceNumber, String team) {
    if (name == null || name.isBlank()) throw new IllegalArgumentException("Rider name must not be blank");
    this.id = id;
    this.name = name;
    this.raceNumber = raceNumber;
    this.team = team;
  }

  public RiderId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public int raceNumber() {
    return raceNumber;
  }

  public String team() {
    return team;
  }
}
