package com.restaurant.dto;

public record TableResponse(
        Long id,
        Integer tableNumber,
        Integer capacity
) {
}
