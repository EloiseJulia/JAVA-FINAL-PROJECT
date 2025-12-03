package com.restaurant.reservation_api.dto.response;

public record CustomerResponse(
        Long id,
        String name,
        String phone,
        String email
) {
    public static CustomerResponse from(com.restaurant.reservation_api.model.Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getPhone(), c.getEmail());
    }
}