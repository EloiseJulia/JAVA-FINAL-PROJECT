package com.restaurant.dto.response;

public record TableResponse(
        Long id,
        String name,
        int capacity
) {
}
