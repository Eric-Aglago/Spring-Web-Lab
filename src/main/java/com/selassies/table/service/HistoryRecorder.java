package com.selassies.table.service;

import com.selassies.table.model.HistoryEvent;
import com.selassies.table.model.HistoryEventType;
import com.selassies.table.model.Reservation;
import com.selassies.table.repository.HistoryRepository;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class HistoryRecorder {

    private final HistoryRepository history;
    private final Clock clock;

    public HistoryRecorder(HistoryRepository history, Clock clock) {
        this.history = history;
        this.clock = clock;
    }

    public void recordCreated(Reservation created) {
        append(HistoryEventType.CREATED, null, created);
    }

    public void recordChanged(Reservation before, Reservation after) {
        append(HistoryEventType.CHANGED, before, after);
    }

    public void recordCancelled(Reservation cancelled) {
        append(HistoryEventType.CANCELLED, cancelled, null);
    }

    private void append(HistoryEventType type, Reservation before, Reservation after) {
        history.append(new HistoryEvent(type, clock.instant(), before, after));
    }
}
