package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCustomerRequest {
    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String fullName;

    private String phoneNumber;
}