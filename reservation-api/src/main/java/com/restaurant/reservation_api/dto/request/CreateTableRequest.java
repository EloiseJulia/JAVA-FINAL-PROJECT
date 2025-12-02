package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTableRequest(
    @NotNull(message = "Restaurant ID is required")
    Long restaurantId,

    @NotNull(message = "Table number is required")
    @Positive(message = "Table number must be positive")
    Integer tableNumber,

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be positive")
    @Min(value = 1, message = "Capacity must be at least 1")
    Integer capacity
) {
}

