package com.restaurant.dto;

public record RestaurantTableResponse(
        Long id,
        Integer tableNumber,
        Integer capacity
) {}
