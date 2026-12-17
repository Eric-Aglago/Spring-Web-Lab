package com.selassies.table.service;

import com.selassies.table.dto.ReservationResponse;
import com.selassies.table.dto.ReserveTableRequest;
import com.selassies.table.model.Reservation;
import org.springframework.stereotype.Service;

/** Reserves a table for a diner, one request at a time. */
@Service
public class TableReservationService {

    private final BookingLock lock;
    private final TableBooker booker;

    public TableReservationService(BookingLock lock, TableBooker booker) {
        this.lock = lock;
        this.booker = booker;
    }

    public ReservationResponse reserve(Long tableId, ReserveTableRequest request) {
        Reservation requested = toReservation(tableId, request);
        Reservation booked = lock.runExclusively(() -> booker.book(requested));
        return ReservationService.toResponse(booked);
    }

    private Reservation toReservation(Long tableId, ReserveTableRequest request) {
        return new Reservation(null, tableId, request.date(), request.time(),
                request.partySize(), request.guestName(), request.phone());
    }
}
