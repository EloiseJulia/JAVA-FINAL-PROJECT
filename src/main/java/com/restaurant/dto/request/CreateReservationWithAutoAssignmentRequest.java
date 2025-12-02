package com.restaurant.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationWithAutoAssignmentRequest(
    @NotNull(message = "Restaurant ID is required")
    Long restaurantId,
    
    @NotNull(message = "Customer ID is required")
    Long customerId,
    
    @NotNull(message = "Date is required")
    LocalDate date,
    
    @NotNull(message = "Preferred time is required")
    LocalTime preferredTime,
    
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    Integer numberOfGuests,
    
    Boolean flexibleTime
) {
}

