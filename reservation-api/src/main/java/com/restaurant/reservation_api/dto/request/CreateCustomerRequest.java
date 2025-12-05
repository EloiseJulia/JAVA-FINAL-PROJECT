package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateCustomerRequest(
        @NotBlank(message = "Full name is required") String fullName,

        @Email(message = "Invalid email format") String email,

        @Pattern(regexp = "\\+?[0-9\\s-]{10,}", message = "Invalid phone number") String phone) {
}