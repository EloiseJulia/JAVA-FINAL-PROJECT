package com.restaurant.reservation_api.dto.response;

import java.util.List;

public class RestaurantReviewSummary {
    private Double averageRating;
    private Integer totalReviews;
    private List<ReviewResponse> reviews;

    public RestaurantReviewSummary(Double averageRating, List<ReviewResponse> reviews) {
        this.averageRating = averageRating;
        this.reviews = reviews;
        this.totalReviews = reviews.size();
    }
    // Getters
    public Double getAverageRating() { return averageRating; }
    public Integer getTotalReviews() { return totalReviews; }
    public List<ReviewResponse> getReviews() { return reviews; }
}