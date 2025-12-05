package com.restaurant.reservation_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalTime;

public record CreateRestaurantRequest(
        @NotBlank(message = "Restaurant name is required") String name,

        @NotBlank(message = "Address is required") String address,

        @Pattern(regexp = "\\+?[0-9\\s-]{10,}", message = "Invalid phone number") String phone,

        @Email(message = "Invalid email format") String email,

        @NotNull(message = "Opening time is required") @JsonFormat(pattern = "HH:mm") LocalTime openingTime,

        @NotNull(message = "Closing time is required") @JsonFormat(pattern = "HH:mm") LocalTime closingTime) {
}