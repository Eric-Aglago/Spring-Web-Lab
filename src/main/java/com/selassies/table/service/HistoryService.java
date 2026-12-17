package com.selassies.table.service;

import com.selassies.table.dto.BookingDetails;
import com.selassies.table.dto.HistoryEventResponse;
import com.selassies.table.exception.NotFoundException;
import com.selassies.table.model.HistoryEvent;
import com.selassies.table.model.Reservation;
import com.selassies.table.repository.HistoryRepository;
import com.selassies.table.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoryService {

    private final HistoryRepository history;
    private final ReservationRepository reservations;

    public HistoryService(HistoryRepository history, ReservationRepository reservations) {
        this.history = history;
        this.reservations = reservations;
    }

    public List<HistoryEventResponse> historyOf(Long reservationId) {
        List<HistoryEvent> events = history.findByReservationId(reservationId);
        if (events.isEmpty() && reservations.findById(reservationId).isEmpty()) {
            throw new NotFoundException("Reservation " + reservationId + " not found");
        }
        return events.stream().map(this::toResponse).toList();
    }

    private HistoryEventResponse toResponse(HistoryEvent event) {
        return new HistoryEventResponse(event.type().name(), event.occurredAt(),
                toDetails(event.before()), toDetails(event.after()));
    }

    private BookingDetails toDetails(Reservation reservation) {
        if (reservation == null) {
            return null;
        }
        return new BookingDetails(reservation.getTableId(), reservation.getDate(),
                reservation.getTime(), reservation.getPartySize());
    }
}
