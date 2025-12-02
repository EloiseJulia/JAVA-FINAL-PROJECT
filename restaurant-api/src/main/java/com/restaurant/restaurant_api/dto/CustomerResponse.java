package com.restaurant.restaurant_api.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone) {
}