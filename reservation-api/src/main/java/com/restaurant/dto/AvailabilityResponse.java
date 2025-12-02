package com.restaurant.dto;

import java.time.LocalTime;
import java.util.List;

public record AvailabilityResponse(
        Long restaurantId,
        List<LocalTime> availableTimes
) {
}
