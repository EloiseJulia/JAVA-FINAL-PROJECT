package com.restaurant.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalTime;

public record CreateRestaurantRequest(
        
        @NotBlank(message = "Restaurant name is required")
        String name,
        
        @NotBlank(message = "Address is required")
        String address,
        
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[\\d\\-+() ]+$", message = "Invalid phone number format")
        String phone,
        
        @NotNull(message = "Opening time is required")
        @JsonFormat(pattern = "HH:mm")
        LocalTime openingTime,
        
        @NotNull(message = "Closing time is required")
        @JsonFormat(pattern = "HH:mm")
        LocalTime closingTime
) {
}

