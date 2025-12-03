package com.restaurant.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateReservationRequest {

    // Must be in the future or present (Crucial validation)
    @NotNull(message = "Start time is required")
    @FutureOrPresent(message = "Reservation cannot be made for a past time")
    private LocalDateTime startTime;

    // We rely on the Service layer to calculate endTime based on restaurant policy.

    @Min(value = 1, message = "Number of guests must be at least 1")
    private int numberOfGuests;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Table ID is required")
    private Long tableId;

    // All DTOs must have standard Getters and Setters
    // for Spring MVC to automatically map JSON to the object.

    // Getters and Setters (REQUIRED)
    // ...
}