package com.restaurant.dto.response;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        int loyaltyPoints // Add customer's loyalty points to the response
) {
}
