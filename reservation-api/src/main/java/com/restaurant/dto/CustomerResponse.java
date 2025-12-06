package com.restaurant.dto;

public record CustomerResponse(
        Long id,
        String fullName,
        String email
) {
}
