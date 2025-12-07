package com.restaurant.restaurant_api.dto.request.table;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateTableRequest {
    @Min(value = 1, message = "Table number must be positive")
    private Integer tableNumber;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    private String location;
    private String description;
}