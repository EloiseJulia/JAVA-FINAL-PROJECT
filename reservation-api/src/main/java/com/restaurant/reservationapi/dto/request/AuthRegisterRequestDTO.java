package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthRegisterRequestDTO(
        @Email @NotBlank String email,
        @NotBlank String name,
        String phone,
        @NotBlank @Size(min = 6, max = 100) String password) {
}



