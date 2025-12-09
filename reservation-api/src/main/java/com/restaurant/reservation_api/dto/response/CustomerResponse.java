package com.restaurant.reservation_api.dto.response;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber
) {
    public static CustomerResponse fromEntity(com.restaurant.reservation_api.model.Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );
    }
}
