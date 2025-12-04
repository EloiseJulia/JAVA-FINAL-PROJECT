package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

public record CreateCustomerRequest(
        @NotBlank(message = "Name is required") @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters") String name,

        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") @Size(max = 100, message = "Email cannot exceed 100 characters") String email,

        @NotBlank(message = "Phone is required") @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone must be 10-15 digits") String phone) {
}