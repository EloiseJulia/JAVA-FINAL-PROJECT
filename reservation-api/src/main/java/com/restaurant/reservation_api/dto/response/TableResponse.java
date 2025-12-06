package com.restaurant.dto.response;

import lombok.Builder;

@Builder
public record TableResponse(Long id, int tableNumber, int seats) {
}