package com.restaurant.restaurant_api.dto.response.table;

public class TableResponse {

    private Long id;
    private Integer capacity;
    private Long restaurantId;

    // Constructor
    public TableResponse(Long id, Integer capacity, Long restaurantId) {
        this.id = id;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
