package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        @NotNull(message = "Customer ID is required") @Positive(message = "Customer ID must be positive") Long customerId,

        @NotNull(message = "Table ID is required") @Positive(message = "Table ID must be positive") Long tableId,

        @NotNull(message = "Date is required") @FutureOrPresent(message = "Reservation date cannot be in the past") LocalDate date,

        @NotNull(message = "Start time is required") LocalTime startTime,

        @NotNull(message = "Guest count is required") @Min(value = 1, message = "Guest count must be at least 1") @Max(value = 20, message = "Guest count cannot exceed 20") Integer guestCount) {
}