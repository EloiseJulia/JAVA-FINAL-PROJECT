package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.restaurant.util.Constants;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        
        @NotNull(message = "Restaurant ID is required")
        @Positive(message = "Restaurant ID must be positive")
        Long restaurantId,
        
        @NotNull(message = "Table ID is required")
        @Positive(message = "Table ID must be positive")
        Long tableId,
        
        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId,
        
        @NotNull(message = "Reservation date is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate reservationDate,
        
        @NotNull(message = "Reservation time is required")
        @JsonFormat(pattern = "HH:mm")
        LocalTime reservationTime,
        
        @NotNull(message = "Number of guests is required")
        @Min(value = Constants.MIN_GUESTS, message = "Number of guests must be at least 1")
        Integer numberOfGuests
) {
}

