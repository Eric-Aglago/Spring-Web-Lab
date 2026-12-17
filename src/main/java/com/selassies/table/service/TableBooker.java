package com.selassies.table.service;

import com.selassies.table.exception.NotFoundException;
import com.selassies.table.exception.TableTakenException;
import com.selassies.table.model.DiningTable;
import com.selassies.table.model.Reservation;
import com.selassies.table.repository.DiningTableRepository;
import com.selassies.table.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Checks a requested booking and saves it. Callers must hold the {@link BookingLock}. */
@Component
public class TableBooker {

    private static final Logger LOG = LoggerFactory.getLogger(TableBooker.class);

    private final DiningTableRepository tables;
    private final ReservationRepository reservations;
    private final BookingRules rules;
    private final TableSchedule schedule;
    private final HistoryRecorder history;

    public TableBooker(DiningTableRepository tables, ReservationRepository reservations,
                       BookingRules rules, TableSchedule schedule, HistoryRecorder history) {
        this.tables = tables;
        this.reservations = reservations;
        this.rules = rules;
        this.schedule = schedule;
        this.history = history;
    }

    public Reservation book(Reservation requested) {
        rules.check(requested, findTable(requested.getTableId()));
        requireFree(requested);
        return save(requested);
    }

    private DiningTable findTable(Long tableId) {
        return tables.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Table " + tableId + " not found"));
    }

    private void requireFree(Reservation requested) {
        if (!schedule.isFree(requested.getTableId(), requested.startsAt())) {
            LOG.info("Refused a booking: table {} is taken", requested.getTableId());
            throw new TableTakenException(requested.getTableId());
        }
    }

    private Reservation save(Reservation requested) {
        Reservation booked = reservations.save(requested);
        history.recordCreated(booked);
        LOG.info("Booked table {} as reservation {}", booked.getTableId(), booked.getId());
        return booked;
    }
}
