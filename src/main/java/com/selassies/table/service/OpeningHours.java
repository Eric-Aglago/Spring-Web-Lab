package com.selassies.table.service;

import com.selassies.table.config.BookingProperties;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.LongStream;

/** Knows which times a booking may start, and whether a time has already passed. */
@Component
public class OpeningHours {

    private final List<LocalTime> startTimes;
    private final Clock clock;

    public OpeningHours(BookingProperties booking, Clock clock) {
        this.startTimes = startTimesFrom(booking);
        this.clock = clock;
    }

    public List<LocalTime> startTimes() {
        return startTimes;
    }

    public boolean hasPassed(LocalDateTime start) {
        return start.isBefore(LocalDateTime.now(clock));
    }

    private List<LocalTime> startTimesFrom(BookingProperties booking) {
        Duration interval = booking.startInterval();
        long lastStep = Duration.between(booking.firstStart(), booking.lastStart())
                .dividedBy(interval);
        return LongStream.rangeClosed(0, lastStep)
                .mapToObj(step -> booking.firstStart().plus(interval.multipliedBy(step)))
                .toList();
    }
}
