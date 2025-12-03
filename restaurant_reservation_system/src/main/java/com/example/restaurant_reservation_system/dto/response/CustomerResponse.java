package com.example.restaurant_reservation_system.dto.response;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber
) {
    public static CustomerResponse fromEntity(com.example.restaurant_reservation_system.model.Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );
    }
}
