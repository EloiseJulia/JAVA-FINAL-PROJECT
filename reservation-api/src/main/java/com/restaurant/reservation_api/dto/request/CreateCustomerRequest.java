package com.restaurant.reservation_api.dto.request;

public record CreateCustomerRequest(
                String name,
                String email,
                String phone) {
}