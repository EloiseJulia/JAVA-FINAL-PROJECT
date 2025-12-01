// src/main/java/com/restaurant/dto/RestaurantDTO.java
package com.restaurant.dto;

import lombok.Data;

@Data
public class RestaurantDTO {
    private Long id;
    private String name;
    private String address;
    private String phone;
}