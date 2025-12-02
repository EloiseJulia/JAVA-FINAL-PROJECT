package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record AvailabilityResponse(
        Long restaurantId,
        LocalDate date,
        List<LocalTime> availableTimeSlots
) {
}


