package com.daemonsoft.bmxrace.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("riders")
public class RiderEntity {

  @Id
  private UUID id;

  @Column("name")
  private String name;

  @Column("race_number")
  private int raceNumber;

  @Column("team")
  private String team;

  public RiderEntity() {
  }

  public RiderEntity(UUID id, String name, int raceNumber, String team) {
    this.id = id;
    this.name = name;
    this.raceNumber = raceNumber;
    this.team = team;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getRaceNumber() {
    return raceNumber;
  }

  public void setRaceNumber(int raceNumber) {
    this.raceNumber = raceNumber;
  }

  public String getTeam() {
    return team;
  }

  public void setTeam(String team) {
    this.team = team;
  }
}
