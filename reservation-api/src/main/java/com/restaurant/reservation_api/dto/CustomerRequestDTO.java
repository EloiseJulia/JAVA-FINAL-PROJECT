package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CustomerRequestDTO {
    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    private String phone;
}