package com.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull(message = "Restaurant id is required")
        Long restaurantId,
        @NotNull(message = "Table id is required")
        Long tableId,
        @NotNull(message = "Customer id is required")
        Long customerId,
        @NotNull(message = "Reservation time is required")
        @Future(message = "Reservation time must be in the future")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime reservationTime,
        @NotNull(message = "Number of guests is required")
        @Min(value = 1, message = "Number of guests must be at least 1")
        Integer numberOfGuests
) {
}
