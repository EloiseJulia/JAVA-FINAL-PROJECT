package com.restaurant.restaurant_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateTableRequest {

    @NotNull(message = "Table number is required")
    private Integer tableNumber;

    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;

    // Getters & Setters
    public Integer getTableNumber() { return tableNumber; }
    public void setTableNumber(Integer tableNumber) { this.tableNumber = tableNumber; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
