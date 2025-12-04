package com.restaurant.reservation_api.dto.response;

import java.util.List;

public record RestaurantReviewsResponse(
    Long restaurantId,
    String restaurantName,
    Double averageRating,
    Long totalReviews,
    List<ReviewResponse> reviews
) {
}

