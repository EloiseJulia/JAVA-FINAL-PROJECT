package com.restaurant.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(
        @NotNull(message = "Restaurant ID is required")
        Long restaurantId,

        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Date is required")
        @FutureOrPresent(message = "Date must be in the future or present")
        LocalDate date,

        @NotNull(message = "Time is required")
        LocalTime time,

        @NotNull(message = "Guest count is required")
        @Min(value = 1, message = "Guest count must be at least 1")
        Integer guestCount
) {
}

