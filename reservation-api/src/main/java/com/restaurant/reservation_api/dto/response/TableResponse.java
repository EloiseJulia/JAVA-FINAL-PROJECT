package com.restaurant.reservation_api.dto.response;

public record TableResponse(
        Long id,
        Integer tableNumber,
        Integer capacity,
        Long restaurantId
) {
}


