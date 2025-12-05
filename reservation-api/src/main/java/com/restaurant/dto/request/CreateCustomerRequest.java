package com.restaurant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateCustomerRequest {
    @NotBlank
    public String fullName;
    @Email @NotBlank
    public String email;
    public String phone;
}
