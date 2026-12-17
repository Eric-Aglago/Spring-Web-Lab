package com.selassies.table.service;

import com.selassies.table.dto.AvailabilityQuery;
import com.selassies.table.dto.AvailableTableResponse;
import com.selassies.table.model.DiningTable;
import com.selassies.table.repository.DiningTableRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Finds free slots using the same opening hours and overlap rule as booking a table. */
@Service
public class AvailabilityService {

    private final DiningTableRepository tables;
    private final OpeningHours openingHours;
    private final TableSchedule schedule;

    public AvailabilityService(DiningTableRepository tables, OpeningHours openingHours,
                               TableSchedule schedule) {
        this.tables = tables;
        this.openingHours = openingHours;
        this.schedule = schedule;
    }

    public List<AvailableTableResponse> findFreeSlots(AvailabilityQuery query) {
        return tables.findAll().stream()
                .filter(table -> table.getSeats() >= query.partySize())
                .map(table -> toResponse(table, freeTimes(table.getId(), query.date())))
                .filter(available -> !available.freeTimes().isEmpty())
                .toList();
    }

    private List<LocalTime> freeTimes(Long tableId, LocalDate date) {
        return openingHours.startTimes().stream()
                .filter(time -> canBook(tableId, date.atTime(time)))
                .toList();
    }

    private boolean canBook(Long tableId, LocalDateTime start) {
        return !openingHours.hasPassed(start) && schedule.isFree(tableId, start);
    }

    private AvailableTableResponse toResponse(DiningTable table, List<LocalTime> freeTimes) {
        return new AvailableTableResponse(table.getId(), table.getLabel(), table.getSeats(),
                table.getArea(), freeTimes);
    }
}
