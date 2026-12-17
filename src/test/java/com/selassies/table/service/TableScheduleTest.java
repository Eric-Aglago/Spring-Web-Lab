package com.selassies.table.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.selassies.table.config.BookingProperties;
import com.selassies.table.repository.ReservationRepository;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** The sample data has table 2 booked from 19:00 to 21:00 on 12 December 2026. */
class TableScheduleTest {

    private static final Long BOOKED_TABLE = 2L;

    private final TableSchedule schedule = new TableSchedule(
            new ReservationRepository(),
            new BookingProperties(LocalTime.NOON, LocalTime.of(20, 0),
                    Duration.ofMinutes(30), Duration.ofHours(2)));

    @Test
    void isTakenWhenTheNewBookingStartsDuringAnother() {
        assertThat(schedule.isFree(BOOKED_TABLE, at(20, 30))).isFalse();
    }

    @Test
    void isTakenWhenTheNewBookingRunsIntoAnother() {
        assertThat(schedule.isFree(BOOKED_TABLE, at(17, 30))).isFalse();
    }

    @Test
    void isFreeAsSoonAsTheEarlierBookingEnds() {
        assertThat(schedule.isFree(BOOKED_TABLE, at(21, 0))).isTrue();
    }

    @Test
    void isFreeWhenTheNewBookingEndsAsTheNextOneStarts() {
        assertThat(schedule.isFree(BOOKED_TABLE, at(17, 0))).isTrue();
    }

    @Test
    void ignoresBookingsForOtherTables() {
        assertThat(schedule.isFree(3L, at(19, 0))).isTrue();
    }

    private LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(2026, 12, 12, hour, minute);
    }
}
