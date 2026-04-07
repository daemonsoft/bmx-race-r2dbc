package com.daemonsoft.bmxrace.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("event_entries")
public class EventEntryEntity {

  @Id
  private UUID id;

  @Column("event_id")
  private UUID eventId;

  @Column("rider_id")
  private UUID riderId;

  @Column("moto_name")
  private String motoName;

  @Column("grid_position")
  private int gridPosition;

  @Column("finish_position")
  private int finishPosition;

  public EventEntryEntity() {
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public UUID getEventId() {
    return eventId;
  }

  public void setEventId(UUID eventId) {
    this.eventId = eventId;
  }

  public UUID getRiderId() {
    return riderId;
  }

  public void setRiderId(UUID riderId) {
    this.riderId = riderId;
  }

  public String getMotoName() {
    return motoName;
  }

  public void setMotoName(String motoName) {
    this.motoName = motoName;
  }

  public int getGridPosition() {
    return gridPosition;
  }

  public void setGridPosition(int gridPosition) {
    this.gridPosition = gridPosition;
  }

  public int getFinishPosition() {
    return finishPosition;
  }

  public void setFinishPosition(int finishPosition) {
    this.finishPosition = finishPosition;
  }
}
