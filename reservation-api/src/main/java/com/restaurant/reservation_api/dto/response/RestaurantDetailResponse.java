package com.restaurant.dto.response;

import java.util.List;
import lombok.Builder;

@Builder
public record RestaurantDetailResponse(
        Long id, String name, String address,
        List<TableResponse> tables) {
}