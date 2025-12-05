package com.restaurant.dto.request;

public class CreateTableRequest {
    private int tableNumber;
    private int capacity;
    private Long restaurantId;

    // Constructors
    public CreateTableRequest() {
    }

    public CreateTableRequest(int tableNumber, int capacity, Long restaurantId) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
    }

    // Getters and Setters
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