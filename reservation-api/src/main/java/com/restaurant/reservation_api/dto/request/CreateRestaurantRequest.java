package com.restaurant.reservation_api.dto.request;

import java.time.LocalTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRestaurantRequest {
    // Name is optional in update
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone is required")
    private String phone;

    @NotNull(message = "Opentime is required")
    private LocalTime openTime;

    @NotNull(message = "Closetime is required")
    private LocalTime closeTime;

    private List<CreateTableRequest> tables;
}
