package com.selassies.table.service;

import com.selassies.table.exception.InvalidBookingException;
import com.selassies.table.model.DiningTable;
import com.selassies.table.model.Reservation;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** Checks the rules a diner can correct: the time must be valid and the party must fit. */
@Component
public class BookingRules {

    private final OpeningHours openingHours;

    public BookingRules(OpeningHours openingHours) {
        this.openingHours = openingHours;
    }

    public void check(Reservation requested, DiningTable table) {
        Map<String, String> problems = new LinkedHashMap<>();
        if (openingHours.hasPassed(requested.startsAt())) {
            problems.put("date", "must not be in the past");
        }
        if (!openingHours.startTimes().contains(requested.getTime())) {
            problems.put("time", "must be one of the bookable start times");
        }
        if (requested.getPartySize() > table.getSeats()) {
            problems.put("partySize", "must not be more than " + table.getSeats());
        }
        if (!problems.isEmpty()) {
            throw new InvalidBookingException(problems);
        }
    }
}
