package com.restaurant.dto.response;

public class RestaurantTableResponse {
    public Long id;
    public Integer tableNumber;
    public Integer capacity;

    public RestaurantTableResponse(Long id, Integer tableNumber, Integer capacity) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }
}
