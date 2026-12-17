package com.selassies.table.dto;

import java.time.Instant;

public record HistoryEventResponse(String type, Instant occurredAt,
                                   BookingDetails before, BookingDetails after) {
}
