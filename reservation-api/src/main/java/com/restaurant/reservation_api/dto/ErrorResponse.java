// src/main/java/com/restaurant/reservation_api/dto/ErrorResponse.java
package com.restaurant.reservation_api.dto;

import lombok.Value;

/**
 * DTO for error responses.
 */
@Value
public class ErrorResponse {
    String message;
    int status;
}