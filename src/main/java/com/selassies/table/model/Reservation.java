package com.selassies.table.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class Reservation {
    private final Long id;
    private final Long tableId;
    private final LocalDate date;
    private final LocalTime time;
    private final int partySize;
    private final String guestName;
    private final String phone;

    public Reservation(Long id, Long tableId, LocalDate date, LocalTime time,
                       int partySize, String guestName, String phone) {
        this.id = id;
        this.tableId = tableId;
        this.date = date;
        this.time = time;
        this.partySize = partySize;
        this.guestName = guestName;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public Long getTableId() {
        return tableId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public int getPartySize() {
        return partySize;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDateTime startsAt() {
        return LocalDateTime.of(date, time);
    }

    /** Compares everything the diner chose or typed, but not the id. */
    public boolean hasSameDetailsAs(Reservation other) {
        return details().equals(other.details());
    }

    private List<Object> details() {
        return List.of(tableId, date, time, partySize, guestName, phone);
    }
}
