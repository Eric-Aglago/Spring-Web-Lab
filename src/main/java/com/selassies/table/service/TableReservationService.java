package com.selassies.table.service;

import com.selassies.table.dto.ReservationResponse;
import com.selassies.table.dto.ReserveTableRequest;
import com.selassies.table.model.Reservation;
import org.springframework.stereotype.Service;

/** Reserves a table for a diner, one request at a time. */
@Service
public class TableReservationService {

    private final BookingLock lock;
    private final RetryGuard retryGuard;

    public TableReservationService(BookingLock lock, RetryGuard retryGuard) {
        this.lock = lock;
        this.retryGuard = retryGuard;
    }

    public ReservationResponse reserve(Long tableId, ReserveTableRequest request,
                                       String keyValue) {
        IdempotencyKey key = new IdempotencyKey(keyValue);
        Reservation requested = toReservation(tableId, request);
        Reservation booked = lock.runExclusively(() -> retryGuard.bookOnce(key, requested));
        return ReservationService.toResponse(booked);
    }

    private Reservation toReservation(Long tableId, ReserveTableRequest request) {
        return new Reservation(null, tableId, request.date(), request.time(),
                request.partySize(), request.guestName(), request.phone());
    }
}
