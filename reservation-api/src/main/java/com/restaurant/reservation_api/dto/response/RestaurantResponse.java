package com.restaurant.dto.response;

import lombok.Builder;

@Builder
public record RestaurantResponse(Long id, String name, String address, String phone) {
}