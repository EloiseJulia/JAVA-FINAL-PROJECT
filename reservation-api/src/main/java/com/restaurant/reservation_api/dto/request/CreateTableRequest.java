package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateTableRequest(
        @NotBlank(message = "Table number is required") String tableNumber,

        @Min(value = 1, message = "Capacity must be at least 1") Integer capacity) {
}