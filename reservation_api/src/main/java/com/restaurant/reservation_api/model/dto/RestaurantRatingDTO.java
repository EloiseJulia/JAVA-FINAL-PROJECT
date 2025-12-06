package com.restaurant.reservation_api.model.dto;

public class RestaurantRatingDTO {
    private Long restaurantId;
    private Double averageRating;

    public RestaurantRatingDTO(Long restaurantId, Double averageRating) {
        this.restaurantId = restaurantId;
        this.averageRating = (averageRating != null) ? averageRating : 0.0;
    }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
}