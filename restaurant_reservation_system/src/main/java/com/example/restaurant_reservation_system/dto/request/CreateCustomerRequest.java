package com.example.restaurant_reservation_system.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateCustomerRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @Pattern(regexp = "\\+?[0-9\\s\\-()]{7,}") String phoneNumber
) {}