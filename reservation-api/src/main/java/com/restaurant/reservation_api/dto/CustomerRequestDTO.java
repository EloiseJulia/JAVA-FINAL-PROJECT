// src/main/java/com/restaurant/reservation_api/dto/CustomerRequestDTO.java
package com.restaurant.reservation_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO for registering a customer.
 */
@Data
public class CustomerRequestDTO {
    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    private String phone;
}