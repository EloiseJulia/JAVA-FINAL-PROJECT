package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

/**
 * DTO for creating a new table
 */
public class TableRequest {

    @NotNull(message = "Table number is required")
    @Positive(message = "Table number must be positive")
    private Integer tableNumber;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Table capacity must be at least 1")
    private Integer capacity;

    @NotNull(message = "Restaurant ID is required")
    @Positive(message = "Restaurant ID must be positive")
    private Long restaurantId;

    // Constructors
    public TableRequest() {
    }

    public TableRequest(Integer tableNumber, Integer capacity, Long restaurantId) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
    }

    // Getters and Setters
    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}
