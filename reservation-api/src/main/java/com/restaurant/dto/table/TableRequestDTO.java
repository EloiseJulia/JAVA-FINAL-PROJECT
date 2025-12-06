package com.restaurant.dto.table;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TableRequestDTO {
    @NotBlank(message = "Table number is required")
    private String tableNumber; // e.g. "A1", "T12"
    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}
