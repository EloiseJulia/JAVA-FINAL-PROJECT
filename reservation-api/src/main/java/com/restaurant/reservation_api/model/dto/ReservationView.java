package com.restaurant.reservation_api.model.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.restaurant.reservation_api.domain.ReservationStatus;

        // reservation DTO
public record ReservationView(
        Long id,
        Long customerId,
        Long diningTableId,
        Long restaurantId,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        int partySize,
        ReservationStatus status,
        Instant createdAt
) {
}
