package com.selassies.table.repository;

import com.selassies.table.model.HistoryEvent;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Events can be added and read, but never changed or removed. */
@Repository
public class HistoryRepository {

    private final List<HistoryEvent> events = new CopyOnWriteArrayList<>();

    public void append(HistoryEvent event) {
        events.add(event);
    }

    public List<HistoryEvent> findByReservationId(Long reservationId) {
        return events.stream()
                .filter(event -> event.reservationId().equals(reservationId))
                .toList();
    }
}
