package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {
    private final Long restaurantId;
    private final String restaurantName;
    private final List<LocalTime> availableTimeSlots;
    
    private AvailabilityResponse(Builder builder) {
        this.restaurantId = builder.restaurantId;
        this.restaurantName = builder.restaurantName;
        this.availableTimeSlots = builder.availableTimeSlots;
    }
    
    // Getters
    public Long getRestaurantId() {
        return restaurantId;
    }
    
    public String getRestaurantName() {
        return restaurantName;
    }
    
    public List<LocalTime> getAvailableTimeSlots() {
        return availableTimeSlots;
    }
    
    // Builder
    public static class Builder {
        private Long restaurantId;
        private String restaurantName;
        private List<LocalTime> availableTimeSlots;
        
        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }
        
        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }
        
        public Builder availableTimeSlots(List<LocalTime> availableTimeSlots) {
            this.availableTimeSlots = availableTimeSlots;
            return this;
        }
        
        public AvailabilityResponse build() {
            return new AvailabilityResponse(this);
        }
    }
    
    public static Builder builder() {
        return new Builder();
    }
}