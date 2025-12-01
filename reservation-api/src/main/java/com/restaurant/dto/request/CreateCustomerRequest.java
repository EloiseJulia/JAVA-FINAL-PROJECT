package com.restaurant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateCustomerRequest(
        @NotBlank(message = "Customer full name is required")
        String fullName,
        @NotBlank(message = "Customer email is required")
        @Email(message = "Customer email is invalid")
        String email,
        String phone
) {
}


