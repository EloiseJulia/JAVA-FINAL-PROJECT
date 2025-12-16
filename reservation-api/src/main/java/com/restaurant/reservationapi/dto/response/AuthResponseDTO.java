package com.restaurant.reservationapi.dto.response;

public record AuthResponseDTO(
        String token,
        Long customerId,
        String email,
        String name) {
}



