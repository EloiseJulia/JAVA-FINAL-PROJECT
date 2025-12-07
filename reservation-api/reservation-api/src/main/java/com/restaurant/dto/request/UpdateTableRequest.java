package com.restaurant.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class UpdateTableRequest {
    @Min(1)
    private int tableNumber;
    @Min(1)
    private int capacity;
    @NotNull
    private Long restaurantId;

    public UpdateTableRequest() {
    }

    public UpdateTableRequest(int tableNumber, int capacity, Long restaurantId) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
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