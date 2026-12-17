package com.selassies.table.service;

import com.selassies.table.dto.ReservationRequest;
import com.selassies.table.dto.ReservationResponse;
import com.selassies.table.exception.NotFoundException;
import com.selassies.table.model.Reservation;
import com.selassies.table.repository.DiningTableRepository;
import com.selassies.table.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservations;
    private final DiningTableRepository tables;
    private final HistoryRecorder history;
    private final BookingLock lock;

    public ReservationService(ReservationRepository reservations, DiningTableRepository tables,
                              HistoryRecorder history, BookingLock lock) {
        this.reservations = reservations;
        this.tables = tables;
        this.history = history;
        this.lock = lock;
    }

    public List<ReservationResponse> list(LocalDate date) {
        List<Reservation> found =
                date == null ? reservations.findAll() : reservations.findByDate(date);
        return found.stream().map(ReservationService::toResponse).toList();
    }

    public ReservationResponse get(Long id) {
        return toResponse(find(id));
    }

    public ReservationResponse create(ReservationRequest request) {
        requireTable(request.tableId());
        return toResponse(lock.runExclusively(() -> saveNew(request)));
    }

    public ReservationResponse update(Long id, ReservationRequest request) {
        return toResponse(lock.runExclusively(() -> saveChange(id, request)));
    }

    public void delete(Long id) {
        lock.runExclusively(() -> cancel(id));
    }

    private Reservation saveNew(ReservationRequest request) {
        Reservation created = reservations.save(toReservation(null, request));
        history.recordCreated(created);
        return created;
    }

    private Reservation saveChange(Long id, ReservationRequest request) {
        Reservation before = find(id);
        requireTable(request.tableId());
        Reservation after = reservations.save(toReservation(id, request));
        history.recordChanged(before, after);
        return after;
    }

    private Reservation cancel(Long id) {
        Reservation cancelled = find(id);
        reservations.deleteById(id);
        history.recordCancelled(cancelled);
        return cancelled;
    }

    private Reservation find(Long id) {
        return reservations.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation " + id + " not found"));
    }

    private void requireTable(Long tableId) {
        if (!tables.existsById(tableId)) {
            throw new NotFoundException("Table " + tableId + " not found");
        }
    }

    private Reservation toReservation(Long id, ReservationRequest request) {
        return new Reservation(id, request.tableId(), request.date(), request.time(),
                request.partySize(), request.guestName(), request.phone());
    }

    static ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(reservation.getId(), reservation.getTableId(),
                reservation.getDate(), reservation.getTime(), reservation.getPartySize(),
                reservation.getGuestName(), reservation.getPhone());
    }
}
