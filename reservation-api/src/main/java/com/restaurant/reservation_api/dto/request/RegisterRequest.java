package com.restaurant.reservation_api.dto.request;

import com.restaurant.reservation_api.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
                @NotBlank(message = "Username is required") String username,

                @Email(message = "Invalid email format") @NotBlank(message = "Email is required") String email,

                @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password,

                @NotBlank(message = "Full name is required") String fullName,

                @Pattern(regexp = "\\+?[0-9\\s-]{10,}", message = "Invalid phone number") String phone,

                @NotNull(message = "Role is required") Role role) {
}