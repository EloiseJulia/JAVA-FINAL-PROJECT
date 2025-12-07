package com.restaurant.restaurant_api.dto.response.restaurant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String email;
    private String description;
    private String cuisineType;
    private OperatingHoursResponse operatingHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}