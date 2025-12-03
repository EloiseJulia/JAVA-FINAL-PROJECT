package com.restaurant.reservation_api.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record AvailabilityResponse(
        Long restaurantId,
        String restaurantName,
        LocalDateTime date,
        List<LocalDateTime> availableSlots
) {}