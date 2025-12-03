// src/main/java/com/restaurant/reservation_api/dto/TableDTO.java
package com.restaurant.reservation_api.dto;

import lombok.Value;

/**
 * DTO for table response.
 */
@Value
public class TableDTO {
    Long id;
    int capacity;
    String tableNumber;
}