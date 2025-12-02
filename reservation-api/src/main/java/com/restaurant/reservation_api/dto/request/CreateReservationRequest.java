package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull(message = "Restaurant ID is required")
        Long restaurantId,

        @NotNull(message = "Reservation date and time is required")
        @Future(message = "Reservation must be in the future")
        LocalDateTime reservationDateTime,

        @NotNull(message = "Number of guests is required")
        @Min(value = 1, message = "Number of guests must be at least 1")
        Integer numberOfGuests,

        @NotNull(message = "Customer ID is required")
        Long customerId
) {
}


