package com.restaurant.dto.response;

import java.util.List;

public record RestaurantDetailResponse(Long id, String name, List<TableResponse> tables) {
}