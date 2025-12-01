package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        @NotNull(message = "Restaurant id is required")
        Long restaurantId,
        @NotNull(message = "Table id is required")
        Long tableId,
        @NotNull(message = "Customer id is required")
        Long customerId,
        @NotNull(message = "Reservation date is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate reservationDate,
        @NotNull(message = "Start time is required")
        @JsonFormat(pattern = "HH:mm")
        LocalTime startTime,
        @Min(value = 1, message = "Guest count must be at least 1")
        int guestCount
) {
}


