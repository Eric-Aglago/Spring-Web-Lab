package com.selassies.table.dto;

import java.time.LocalTime;
import java.util.List;

public record AvailableTableResponse(Long tableId, String label, int seats, String area,
                                     List<LocalTime> freeTimes) {
}
