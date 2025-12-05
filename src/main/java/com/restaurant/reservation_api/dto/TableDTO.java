package com.restaurant.reservation_api.dto;

public record TableDTO(
    Long id,
    String tableNumber,
    Integer capacity
) {
}

