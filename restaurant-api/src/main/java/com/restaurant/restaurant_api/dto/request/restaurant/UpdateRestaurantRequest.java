package com.restaurant.restaurant_api.dto.request.restaurant;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateRestaurantRequest {
    private String name;
    private String address;

    @Pattern(regexp = "^\\+?[0-9\\s-]{10,}$", message = "Invalid phone number format")
    private String phoneNumber;

    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@(.+)$", message = "Invalid email format")
    private String email;

    private String description;
    private String cuisineType;
    private OperatingHoursRequest operatingHours;
}