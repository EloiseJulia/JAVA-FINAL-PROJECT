package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;
import lombok.Builder;

@Builder
public record SlotAvailability(
        int slot, // 0~4
        LocalTime startTime, // 12:00 / 14:00 ...
        LocalTime endTime,
        List<TableResponse> availableTables) {
}