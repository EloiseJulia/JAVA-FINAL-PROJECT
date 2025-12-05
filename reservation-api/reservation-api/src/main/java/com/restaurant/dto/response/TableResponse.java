package com.restaurant.dto.response;

import com.restaurant.model.RestaurantTable;
import com.restaurant.model.restaurant.Restaurant;

public class TableResponse {
    private Long id;
    private int tableNumber;
    private int capacity;
    private Long restaurantId;
    private String restaurantName;

    // Constructors
    public TableResponse() {
    }

    public TableResponse(RestaurantTable table) {
        this.id = table.getId();
        this.tableNumber = table.getTableNumber();
        this.capacity = table.getCapacity();
        if (table.getRestaurant() != null) {
            this.restaurantId = table.getRestaurant().getId();
            this.restaurantName = table.getRestaurant().getName();
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }
}