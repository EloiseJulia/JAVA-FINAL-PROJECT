package com.restaurant.dto.response;

import lombok.Builder;

@Builder
public record CustomerResponse(Long id, String name, String email, String phone) {
}