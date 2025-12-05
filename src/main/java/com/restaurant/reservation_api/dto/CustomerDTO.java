package com.restaurant.reservation_api.dto;

public record CustomerDTO(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phone
) {
}

