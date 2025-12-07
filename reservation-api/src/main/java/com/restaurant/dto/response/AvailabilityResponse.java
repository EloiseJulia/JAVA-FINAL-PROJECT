package com.restaurant.dto.response;

import java.util.List;

public class AvailabilityResponse {

    private Long restaurantId;
    private String restaurantName;
    private String date;
    private List<TimeSlotResponse> availableSlots;

    public AvailabilityResponse() {
    }

    public AvailabilityResponse(Long restaurantId, String restaurantName, 
                               String date, List<TimeSlotResponse> availableSlots) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.availableSlots = availableSlots;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public String getDate() {
        return date;
    }

    public List<TimeSlotResponse> getAvailableSlots() {
        return availableSlots;
    }
}

