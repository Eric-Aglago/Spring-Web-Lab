package com.selassies.table.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.time.LocalTime;

/** The owner's booking settings, read from application.properties. */
@ConfigurationProperties("booking")
public record BookingProperties(LocalTime firstStart, LocalTime lastStart,
                                Duration startInterval, Duration length) {
}
