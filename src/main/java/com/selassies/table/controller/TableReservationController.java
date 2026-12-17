package com.selassies.table.controller;

import com.selassies.table.dto.ReservationResponse;
import com.selassies.table.dto.ReserveTableRequest;
import com.selassies.table.openapi.ConflictResponse;
import com.selassies.table.openapi.CreatedResponse;
import com.selassies.table.openapi.InvalidRequestResponse;
import com.selassies.table.openapi.NotFoundResponse;
import com.selassies.table.service.IdempotencyKey;
import com.selassies.table.service.TableReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/tables/{tableId}/reservations")
public class TableReservationController {

    private final TableReservationService service;

    public TableReservationController(TableReservationService service) {
        this.service = service;
    }

    @Operation(summary = "Reserve a table",
            description = "Safe to retry: the same key and details return the original answer.")
    @PostMapping
    @CreatedResponse
    @InvalidRequestResponse
    @NotFoundResponse
    @ConflictResponse
    public ResponseEntity<ReservationResponse> reserve(
            @PathVariable Long tableId,
            @Parameter(required = true, description = "One unique value per booking attempt, "
                    + "reused for every retry. At most 100 characters.")
            @RequestHeader(name = IdempotencyKey.HEADER, required = false) String idempotencyKey,
            @Valid @RequestBody ReserveTableRequest request) {
        ReservationResponse reserved = service.reserve(tableId, request, idempotencyKey);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/reservations/{id}").buildAndExpand(reserved.id()).toUri();
        return ResponseEntity.created(location).body(reserved);
    }
}
