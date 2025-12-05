package com.restaurant.reservation_api.dto;

import java.time.LocalDateTime;

public record TimeSlotDTO(
    LocalDateTime startTime,
    LocalDateTime endTime,
    Integer availableTables
) {
}

