package com.restaurant.service.model;

import java.time.LocalTime;
import java.util.List;

public record AvailabilitySlot(
        LocalTime startTime,
        LocalTime endTime,
        List<Long> availableTableIds
) {
}






