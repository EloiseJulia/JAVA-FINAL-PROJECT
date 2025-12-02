package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.util.List;

public record AvailabilityResponse(
    Long restaurantId,
    String restaurantName,
    LocalDate date,
    List<AvailableTimeSlotResponse> availableTimeSlots
) {
}

