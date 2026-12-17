package com.selassies.table.web;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Component;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;

import java.util.Map;
import java.util.stream.Collectors;

/** Finds which field could not be read, so the caller knows what to correct. */
@Component
public class UnreadableInputReader {

    private static final String WRONG_FORMAT = "has the wrong format";

    public Map<String, String> problemsIn(MethodArgumentTypeMismatchException failure) {
        return Map.of(failure.getName(), WRONG_FORMAT);
    }

    /** Returns no fields when the body is missing or is not JSON at all. */
    public Map<String, String> problemsIn(HttpMessageNotReadableException failure) {
        if (!(failure.getCause() instanceof JacksonException cause)) {
            return Map.of();
        }
        return cause.getPath().stream()
                .collect(Collectors.toMap(
                        JacksonException.Reference::getPropertyName, field -> WRONG_FORMAT));
    }
}
