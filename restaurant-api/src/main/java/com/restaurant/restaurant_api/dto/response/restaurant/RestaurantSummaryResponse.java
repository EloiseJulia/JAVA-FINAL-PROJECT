package com.restaurant.restaurant_api.dto.response.restaurant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantSummaryResponse {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String cuisineType;
}