package com.selassies.table.service;

import com.selassies.table.exception.InvalidBookingException;

import java.util.Map;

/** The value the app sends to mark a request and all its retries as one booking attempt. */
public record IdempotencyKey(String value) {

    public static final String HEADER = "Idempotency-Key";

    private static final int MAX_LENGTH = 100;

    public IdempotencyKey {
        if (value == null || value.isBlank()) {
            throw new InvalidBookingException(Map.of(HEADER, "is required"));
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidBookingException(
                    Map.of(HEADER, "must be at most " + MAX_LENGTH + " characters"));
        }
    }
}
