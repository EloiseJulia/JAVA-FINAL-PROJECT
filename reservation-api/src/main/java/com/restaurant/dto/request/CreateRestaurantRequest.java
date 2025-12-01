package com.restaurant.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalTime;
import java.util.List;

public record CreateRestaurantRequest(
        @NotBlank(message = "Name is required")
        String name,
        String address,
        String phone,
        @NotNull(message = "Opening time is required")
        LocalTime openingTime,
        @NotNull(message = "Closing time is required")
        LocalTime closingTime,
        @NotEmpty(message = "At least one table is required")
        List<@Valid TableDefinition> tables
) {
    public record TableDefinition(
            @NotBlank(message = "Table name is required")
            String name,
            @Positive(message = "Capacity must be positive")
            int capacity
    ) {
    }
}
