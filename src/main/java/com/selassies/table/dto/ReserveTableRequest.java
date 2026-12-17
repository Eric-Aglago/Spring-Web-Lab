package com.selassies.table.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReserveTableRequest(
        @NotNull LocalDate date,
        @NotNull LocalTime time,
        @NotNull @Min(1) Integer partySize,
        @NotBlank @Size(max = 100) String guestName,
        @NotBlank @Size(max = 30) String phone) {
}
