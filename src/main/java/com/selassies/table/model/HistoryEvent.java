package com.selassies.table.model;

import java.time.Instant;

/** One thing that happened to a reservation. {@code before} or {@code after} may be null. */
public record HistoryEvent(HistoryEventType type, Instant occurredAt,
                           Reservation before, Reservation after) {

    public Long reservationId() {
        return after != null ? after.getId() : before.getId();
    }
}
