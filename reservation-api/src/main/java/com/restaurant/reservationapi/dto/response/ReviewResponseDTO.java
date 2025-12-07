package com.restaurant.reservationapi.dto.response;

import java.time.LocalDateTime;

public record ReviewResponseDTO(
        Long id,
        Long reservationId,
        Long restaurantId,
        int rating,
        String comment,
        LocalDateTime createdAt) {
}

