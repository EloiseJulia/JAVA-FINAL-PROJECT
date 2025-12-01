package com.restaurant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateCustomerRequest {

    @NotBlank(message = "Customer full name is required")
    private String fullName;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Customer email is invalid")
    private String email;

    private String phone;

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}


