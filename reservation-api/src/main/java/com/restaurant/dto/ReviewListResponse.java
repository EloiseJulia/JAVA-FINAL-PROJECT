package com.restaurant.dto;

import java.util.List;

public record ReviewListResponse(
        Long restaurantId,
        Double averageRating,
        List<ReviewResponse> reviews
) {
}
