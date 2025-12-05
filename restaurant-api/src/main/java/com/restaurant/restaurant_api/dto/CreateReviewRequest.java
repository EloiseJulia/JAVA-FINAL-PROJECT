// src/main/java/com/restaurant/restaurant_api/dto/request/CreateReviewRequest.java
package com.restaurant.restaurant_api.dto;

public record CreateReviewRequest(
        Long customerId,
        Long restaurantId,
        int rating,
        String comment) {
}