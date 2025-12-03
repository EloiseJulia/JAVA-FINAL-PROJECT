// src/main/java/com/restaurant/reservation_api/dto/AvailabilityDTO.java
package com.restaurant.reservation_api.dto;

import lombok.Value;
import java.util.List;

/**
 * DTO for availability response.
 */
@Value
public class AvailabilityDTO {
    List<TableDTO> availableTables;
}