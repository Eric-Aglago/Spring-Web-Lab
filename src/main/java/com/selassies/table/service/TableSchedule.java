package com.selassies.table.service;

import com.selassies.table.config.BookingProperties;
import com.selassies.table.repository.ReservationRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/** Answers one question: is this table free at this time? */
@Component
public class TableSchedule {

    private final ReservationRepository reservations;
    private final Duration bookingLength;

    public TableSchedule(ReservationRepository reservations, BookingProperties booking) {
        this.reservations = reservations;
        this.bookingLength = booking.length();
    }

    public boolean isFree(Long tableId, LocalDateTime start) {
        return reservations.findByTableId(tableId).stream()
                .noneMatch(existing -> overlaps(existing.startsAt(), start));
    }

    private boolean overlaps(LocalDateTime existingStart, LocalDateTime newStart) {
        return newStart.isBefore(existingStart.plus(bookingLength))
                && existingStart.isBefore(newStart.plus(bookingLength));
    }
}
