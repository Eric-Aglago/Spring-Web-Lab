package com.selassies.table.controller;

import com.selassies.table.dto.HistoryEventResponse;
import com.selassies.table.openapi.InvalidRequestResponse;
import com.selassies.table.openapi.NotFoundResponse;
import com.selassies.table.openapi.SuccessResponse;
import com.selassies.table.service.HistoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservations/{reservationId}/history")
public class ReservationHistoryController {

    private final HistoryService service;

    public ReservationHistoryController(HistoryService service) {
        this.service = service;
    }

    @GetMapping
    @SuccessResponse
    @InvalidRequestResponse
    @NotFoundResponse
    public List<HistoryEventResponse> history(@PathVariable Long reservationId) {
        return service.historyOf(reservationId);
    }
}
