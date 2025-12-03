// src/main/java/com/restaurant/reservation_api/dto/CustomerDTO.java
package com.restaurant.reservation_api.dto;

import lombok.Value;

/**
 * DTO for customer response.
 */
@Value
public class CustomerDTO {
    Long id;
    String name;
    String email;
    String phone;
}