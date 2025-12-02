package com.restaurant.reservation_api.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record AvailableTimeSlotResponse(
    LocalDateTime startTime,
    List<TableResponse> availableTables
) {
}

