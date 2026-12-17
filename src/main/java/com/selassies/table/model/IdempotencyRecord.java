package com.selassies.table.model;

/** Remembers which reservation a key created, exactly as it was first booked. */
public record IdempotencyRecord(String key, Reservation booked) {
}
