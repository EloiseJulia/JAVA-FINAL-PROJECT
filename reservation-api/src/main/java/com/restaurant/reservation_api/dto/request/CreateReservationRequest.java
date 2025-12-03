package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request body for creating a new reservation.
 * Used in POST /api/reservations
 * All fields are validated before reaching the service layer.
 */
public record CreateReservationRequest(

        @NotNull(message = "Customer ID is required") @Positive(message = "Customer ID must be positive") Long customerId,

        @NotNull(message = "Table ID is required") @Positive(message = "Table ID must be positive") Long tableId,

        @NotNull(message = "Reservation date is required") @FutureOrPresent(message = "Reservation date cannot be in the past") LocalDate date,

        @NotNull(message = "Start time is required") LocalTime startTime,

        @NotNull(message = "Guest count is required") @Min(value = 1, message = "At least 1 guest is required") @Max(value = 20, message = "Maximum 20 guests per reservation") Integer guestCount) {
}