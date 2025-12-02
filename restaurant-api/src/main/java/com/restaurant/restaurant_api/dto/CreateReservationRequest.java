package com.restaurant.restaurant_api.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull(message = "Customer ID is required") Long customerId,

        @NotNull(message = "Table ID is required") Long tableId,

        @FutureOrPresent(message = "Reservation time must be in the present or future") LocalDateTime reservationTime,

        @Min(value = 1, message = "Number of guests must be at least 1") int numberOfGuests) {
}