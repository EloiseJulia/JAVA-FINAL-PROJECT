package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record CreateRestaurantRequest(
        @NotBlank(message = "Restaurant name is required")
        String name,
        @NotBlank(message = "Restaurant address is required")
        String address,
        @NotBlank(message = "Restaurant phone is required")
        String phone,
        @NotBlank(message = "Restaurant city is required")
        String city,
        @NotNull(message = "Opening time is required")
        @JsonFormat(pattern = "HH:mm")
        LocalTime openingTime,
        @NotNull(message = "Closing time is required")
        @JsonFormat(pattern = "HH:mm")
        LocalTime closingTime
) {
}


