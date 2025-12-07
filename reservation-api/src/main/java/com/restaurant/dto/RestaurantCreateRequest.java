package com.restaurant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;

public record RestaurantCreateRequest(
        @NotBlank(message = "Name is required")
        String name,
        @NotBlank(message = "Address is required")
        String address,
        @NotBlank(message = "Phone number is required")
        String phoneNumber,
        @NotNull(message = "Opening time is required")
        LocalTime openingTime,
        @NotNull(message = "Closing time is required")
        LocalTime closingTime,
        @NotEmpty(message = "At least one table is required")
        @Valid
        List<TableRequest> tables
) {
}
