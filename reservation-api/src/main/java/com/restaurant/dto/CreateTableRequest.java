package com.restaurant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for creating a new table in a restaurant.
 */
@Schema(description = "Request to create a new table for a restaurant")
public class CreateTableRequest {

    @Schema(description = "Table number", example = "T1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Table number is required")
    private String tableNumber;

    @Schema(description = "Table capacity (number of guests)", example = "4", requiredMode = Schema.RequiredMode.REQUIRED, minimum = "1")
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    public CreateTableRequest() {
    }

    public CreateTableRequest(String tableNumber, Integer capacity) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}

