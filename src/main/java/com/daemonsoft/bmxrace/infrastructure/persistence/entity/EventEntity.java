package com.daemonsoft.bmxrace.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("events")
public class EventEntity {

  @Id
  private UUID id;

  @Column("name")
  private String name;

  @Column("location")
  private String location;

  public EventEntity() {
  }

  public EventEntity(UUID id, String name, String location) {
    this.id = id;
    this.name = name;
    this.location = location;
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

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }
}
