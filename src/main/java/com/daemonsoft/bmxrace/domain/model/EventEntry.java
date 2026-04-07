package com.daemonsoft.bmxrace.domain.model;

/**
 * Aggregate: one rider's participation in one moto of an event.
 * Captures grid position (gate/qualifying) and finish position.
 * Contains the core domain logic for result analysis.
 */
public final class EventEntry {

  private final EventEntryId id;
  private final EventId eventId;
  private final RiderId riderId;
  private final String motoName;        // e.g. "Moto 1", "Semi", "Final"
  private final int gridPosition;       // qualifying/gate position
  private final int finishPosition;     // actual race finish

  public EventEntry(EventEntryId id, EventId eventId, RiderId riderId,
                    String motoName, int gridPosition, int finishPosition) {
    if (gridPosition < 1) throw new IllegalArgumentException("gridPosition must be >= 1");
    if (finishPosition < 1) throw new IllegalArgumentException("finishPosition must be >= 1");
    this.id = id;
    this.eventId = eventId;
    this.riderId = riderId;
    this.motoName = motoName;
    this.gridPosition = gridPosition;
    this.finishPosition = finishPosition;
  }

  // ── Domain logic ──────────────────────────────────────────────────────────

  /**
   * Positive = moved forward; negative = dropped positions.
   */
  public int positionsGained() {
    return gridPosition - finishPosition;
  }

  /**
   * True when the rider won from pole position.
   */
  public boolean isWireToWire() {
    return gridPosition == 1 && finishPosition == 1;
  }

  // ── Accessors ─────────────────────────────────────────────────────────────

  public EventEntryId id() {
    return id;
  }

  public EventId eventId() {
    return eventId;
  }

  public RiderId riderId() {
    return riderId;
  }

  public String motoName() {
    return motoName;
  }

  public int gridPosition() {
    return gridPosition;
  }

  public int finishPosition() {
    return finishPosition;
  }
}
