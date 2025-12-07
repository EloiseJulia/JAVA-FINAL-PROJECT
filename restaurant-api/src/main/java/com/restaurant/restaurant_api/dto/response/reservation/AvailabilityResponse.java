package com.restaurant.restaurant_api.dto.response.reservation;

public class AvailabilityResponse {

    private Long restaurantId;
    private String availableDateTime;

    public AvailabilityResponse(Long restaurantId, String availableDateTime) {
        this.restaurantId = restaurantId;
        this.availableDateTime = availableDateTime;
    }

    // Getters and Setters
    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getAvailableDateTime() {
        return availableDateTime;
    }

    public void setAvailableDateTime(String availableDateTime) {
        this.availableDateTime = availableDateTime;
    }
}
