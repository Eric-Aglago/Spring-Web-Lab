package com.selassies.table.web;

import com.selassies.table.controller.ReservationHistoryController;
import com.selassies.table.controller.TableReservationController;
import com.selassies.table.exception.IdempotencyKeyReusedException;
import com.selassies.table.exception.InvalidBookingException;
import com.selassies.table.exception.NotFoundException;
import com.selassies.table.exception.TableTakenException;
import com.selassies.table.service.IdempotencyKey;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // The older endpoints answer unreadable input with Spring's default body. The booking app
    // may rely on that, so only these controllers use ApiError for it.
    private static final Set<Class<?>> REPORTS_UNREADABLE_INPUT =
            Set.of(TableReservationController.class, ReservationHistoryController.class);

    private final UnreadableInputReader unreadableInput;

    public GlobalExceptionHandler(UnreadableInputReader unreadableInput) {
        this.unreadableInput = unreadableInput;
    }

    public record ApiError(Instant timestamp, int status, String error, String message,
                           Map<String, String> fields) {
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fields.put(error.getField(), problemWith(error)));
        return build(HttpStatus.BAD_REQUEST, "Invalid request", fields);
    }

    // Spring's own message for a value it cannot convert exposes Java class names.
    private String problemWith(FieldError error) {
        return error.isBindingFailure()
                ? UnreadableInputReader.WRONG_FORMAT
                : error.getDefaultMessage();
    }

    @ExceptionHandler(InvalidBookingException.class)
    public ResponseEntity<ApiError> invalidBooking(InvalidBookingException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), ex.problems());
    }

    @ExceptionHandler(TableTakenException.class)
    public ResponseEntity<ApiError> tableTaken(TableTakenException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(IdempotencyKeyReusedException.class)
    public ResponseEntity<ApiError> keyReused(IdempotencyKeyReusedException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(),
                Map.of(IdempotencyKey.HEADER, "use a new key for a new booking"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadableBody(HttpMessageNotReadableException ex,
                                                   HandlerMethod endpoint) {
        rethrowForOlderEndpoints(ex, endpoint);
        return build(HttpStatus.BAD_REQUEST, "Request body could not be read",
                unreadableInput.problemsIn(ex));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> wrongType(MethodArgumentTypeMismatchException ex,
                                              HandlerMethod endpoint) {
        rethrowForOlderEndpoints(ex, endpoint);
        return build(HttpStatus.BAD_REQUEST, "Invalid request", unreadableInput.problemsIn(ex));
    }

    // Spring falls back to its default response when a handler rethrows the same exception.
    private <E extends RuntimeException> void rethrowForOlderEndpoints(
            E failure, HandlerMethod endpoint) {
        if (!REPORTS_UNREADABLE_INPUT.contains(endpoint.getBeanType())) {
            throw failure;
        }
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message,
                                           Map<String, String> fields) {
        return ResponseEntity.status(status)
                .body(new ApiError(Instant.now(), status.value(), status.getReasonPhrase(),
                        message, fields));
    }
}
