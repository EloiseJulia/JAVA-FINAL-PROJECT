package com.example.restaurant_reservation_system.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import java.util.List;

public record CreateRestaurantRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotNull LocalTime openingTime,
        @NotNull LocalTime closingTime,
        @Valid List<CreateTableRequest> tables
) {}