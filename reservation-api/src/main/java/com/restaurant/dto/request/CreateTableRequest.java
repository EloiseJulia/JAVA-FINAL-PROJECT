package com.restaurant.dto.request;

import com.restaurant.util.Constants;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateTableRequest(
        
        @NotBlank(message = "Table number is required")
        String tableNumber,
        
        @Min(value = Constants.MIN_TABLE_CAPACITY, message = "Table capacity must be at least 1")
        @Max(value = Constants.MAX_TABLE_CAPACITY, message = "Table capacity cannot exceed 20")
        Integer capacity
) {
}

