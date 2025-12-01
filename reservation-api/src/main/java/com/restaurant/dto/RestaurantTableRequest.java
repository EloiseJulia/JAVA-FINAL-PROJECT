package com.restaurant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RestaurantTableRequest(
        @NotNull(message = "Table number is required")
        Integer tableNumber,
        @NotNull(message = "Table capacity is required")
        @Min(value = 1, message = "Table capacity must be at least 1")
        Integer capacity
) {
}
