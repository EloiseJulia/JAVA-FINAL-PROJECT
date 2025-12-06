package com.restaurant.dto;

import lombok.Data;

@Data
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String openTime;
    private String closeTime;
    private int tableCount;
    private double averageRating;
    private int reviewCount;
}