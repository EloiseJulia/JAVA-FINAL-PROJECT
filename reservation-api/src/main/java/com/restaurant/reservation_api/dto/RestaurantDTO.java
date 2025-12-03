// src/main/java/com/restaurant/reservation_api/dto/RestaurantDTO.java
package com.restaurant.reservation_api.dto;

import lombok.Value;
import java.time.LocalTime;
import java.util.List;

/**
 * DTO for restaurant response.
 */
@Value
public class RestaurantDTO {
    Long id;
    String name;
    String address;
    LocalTime openingTime;
    LocalTime closingTime;
    List<TableDTO> tables;
}