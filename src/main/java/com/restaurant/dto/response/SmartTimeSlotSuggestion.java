package com.restaurant.dto.response;

import java.time.LocalTime;

public record SmartTimeSlotSuggestion(
    LocalTime time,
    Integer availableTables,
    Integer recommendedCapacity,
    String recommendation
) {
}

