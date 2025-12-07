package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRegistrationRequestDTO(
        @Email @NotBlank String email,
        @NotBlank String name,
        String phone) {
}
