package com.selassies.table.controller;

import com.selassies.table.dto.AvailabilityQuery;
import com.selassies.table.dto.AvailableTableResponse;
import com.selassies.table.openapi.InvalidRequestResponse;
import com.selassies.table.openapi.SuccessResponse;
import com.selassies.table.service.AvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final AvailabilityService service;

    public AvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    @Operation(summary = "Find free slots for a party",
            description = "Lists tables big enough for the party, with their free start times.")
    @GetMapping
    @SuccessResponse
    @InvalidRequestResponse
    public List<AvailableTableResponse> findFreeSlots(
            @Valid @ParameterObject AvailabilityQuery query) {
        return service.findFreeSlots(query);
    }
}
