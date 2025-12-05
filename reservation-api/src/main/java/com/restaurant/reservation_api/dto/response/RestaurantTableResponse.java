package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.RestaurantTable;

public class RestaurantTableResponse {
    
    private Long id;
    private String tableNumber;
    private Integer capacity;
    private Long restaurantId;
    
   
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public Long getRestaurantId() {
        return restaurantId;
    }
    
    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public static RestaurantTableResponse from(RestaurantTable table) {
        if (table == null) {
            return null;
        }
        RestaurantTableResponse response = new RestaurantTableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        if (table.getRestaurant() != null) {
            response.setRestaurantId(table.getRestaurant().getId());
        }
        return response;
    }
}