// dto/response/AvailabilityResponse.java
package com.restaurant.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class AvailabilityResponse {
    
    private Long restaurantId;
    private String restaurantName;
    private LocalDateTime dateTime;
    private int partySize;
    private List<AvailableTableResponse> availableTables;
    private int totalAvailableTables;
    
    // Getters and Setters
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { 
        this.restaurantName = restaurantName; 
    }
    
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    
    public int getPartySize() { return partySize; }
    public void setPartySize(int partySize) { this.partySize = partySize; }
    
    public List<AvailableTableResponse> getAvailableTables() { return availableTables; }
    public void setAvailableTables(List<AvailableTableResponse> availableTables) { 
        this.availableTables = availableTables; 
    }
    
    public int getTotalAvailableTables() { return totalAvailableTables; }
    public void setTotalAvailableTables(int totalAvailableTables) { 
        this.totalAvailableTables = totalAvailableTables; 
    }
}