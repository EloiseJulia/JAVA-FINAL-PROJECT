package com.restaurant.dto.response;

import java.time.LocalDate;
import java.util.List;

public record AvailabilityResponse(
    Long restaurantId,
    String restaurantName,
    LocalDate date,
    List<AvailableTimeSlot> availableSlots
) {
    public record AvailableTimeSlot(
        String time,
        Integer availableTables
    ) {
    }
}

