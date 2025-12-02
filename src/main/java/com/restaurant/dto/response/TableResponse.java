package com.restaurant.dto.response;

public record TableResponse(
    Long id,
    Integer tableNumber,
    Integer capacity
) {
}

