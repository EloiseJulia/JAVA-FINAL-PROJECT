package com.restaurant.reservation_api.dto.response;

public record ReviewResponse(
        Long id,
        Integer rating,
        String comment,
        String createdAt,
        String updatedAt,
        CustomerResponse customer,
        RestaurantSummary restaurant) {
}