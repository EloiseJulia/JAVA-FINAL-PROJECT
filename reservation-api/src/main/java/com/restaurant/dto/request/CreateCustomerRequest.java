package com.restaurant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateCustomerRequest(
        
        @NotBlank(message = "Customer name is required")
        String name,
        
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,
        
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[\\d\\-+() ]+$", message = "Invalid phone number format")
        String phone
) {
}

