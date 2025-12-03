package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

public record CreateCustomerRequest(
        @NotBlank String name,
        @NotBlank String phone,
        @Email String email
) {}