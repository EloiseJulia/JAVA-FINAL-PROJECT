package com.restaurant.reservation_api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AvailabilityResponse(
    Long restaurantId,
    LocalDateTime date,
    List<TimeSlotDTO> availableTimeSlots
) {
}

