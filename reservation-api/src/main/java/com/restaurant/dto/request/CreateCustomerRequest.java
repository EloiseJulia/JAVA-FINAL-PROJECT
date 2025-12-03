package com.restaurant.dto.request;

import jakarta.validation.constraints.*;

public record CreateCustomerRequest(
        @NotBlank(message = "Name is required") String name,
        @Email(message = "Invalid email") @NotBlank String email,
        @NotBlank(message = "Phone is required") String phone) {
}