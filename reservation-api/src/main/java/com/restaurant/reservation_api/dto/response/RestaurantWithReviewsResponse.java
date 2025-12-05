package com.restaurant.reservation_api.dto.response;

import java.util.List;

public record RestaurantWithReviewsResponse(
        Long id,
        String name,
        String address,
        Double averageRating,
        Integer reviewCount,
        List<ReviewResponse> reviews) {
}