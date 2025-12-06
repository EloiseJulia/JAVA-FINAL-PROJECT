package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCustomerRequest {
    @NotBlank(message = "name is required")
    private String namel;

    // Name is optional in update
    @Email(message = "Email must be valid")
    private String email;
}
