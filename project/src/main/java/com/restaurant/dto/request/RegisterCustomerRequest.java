package com.restaurant.dto.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterCustomerRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "Invalid phone format")
        private String phone;

        @Email(message = "Invalid email format")
        private String email;
}