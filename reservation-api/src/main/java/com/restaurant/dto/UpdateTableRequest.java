package com.restaurant.dto;

import jakarta.validation.constraints.Min;

/**
 * DTO for updating an existing table.
 * All fields are optional - only provided fields will be updated.
 */
public class UpdateTableRequest {

    private String tableNumber;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    public UpdateTableRequest() {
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

