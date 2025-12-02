package com.restaurant.reservation_api.dto.response;


import java.util.List;

public class AvailabilityResponse {
    
    private Boolean available;
    private List<RestaurantTableResponse> availableTables;
    private String message;
    
    // Getter 和 Setter 方法
    public Boolean getAvailable() {
        return available;
    }
    
    public void setAvailable(Boolean available) {
        this.available = available;
    }
    
    public List<RestaurantTableResponse> getAvailableTables() {
        return availableTables;
    }
    
    public void setAvailableTables(List<RestaurantTableResponse> availableTables) {
        this.availableTables = availableTables;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}