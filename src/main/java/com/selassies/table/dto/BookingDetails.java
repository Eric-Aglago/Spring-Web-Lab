package com.selassies.table.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** A booking without the guest's name and phone number. */
public record BookingDetails(Long tableId, LocalDate date, LocalTime time, int partySize) {
}
