package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record CreateReservationRequest(
    @NotNull(message = "Customer ID is required")
    Long customerId,

    @NotNull(message = "Table ID is required")
    Long tableId,

    @NotNull(message = "Reservation date and time is required")
    @Future(message = "Reservation date and time must be in the future")
    LocalDateTime reservationDateTime,

    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    @Min(value = 1, message = "Number of guests must be at least 1")
    Integer numberOfGuests
) {
}

