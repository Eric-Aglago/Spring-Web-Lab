package com.selassies.table.exception;

import java.util.Map;

/** The booking breaks a rule the caller can correct. Problems are keyed by field name. */
public class InvalidBookingException extends RuntimeException {

    private final transient Map<String, String> problems;

    public InvalidBookingException(Map<String, String> problems) {
        super("Invalid request");
        this.problems = Map.copyOf(problems);
    }

    public Map<String, String> problems() {
        return problems;
    }
}
