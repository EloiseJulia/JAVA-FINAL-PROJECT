package com.alex.restaurant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;  // FIXED: Generates getFirstName(), getLastName(), etc.
import lombok.NoArgsConstructor;

@Data  // FIXED: Auto-generates all getters
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCreateRequest {
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank
    @Email(message = "Invalid email format")
    private String email;

    private String phone;
}