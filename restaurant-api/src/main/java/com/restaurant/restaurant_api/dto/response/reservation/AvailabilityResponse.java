package com.restaurant.restaurant_api.dto.response.reservation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {
    private Long restaurantId;
    private Long tableId;
    private LocalDate date;
    private LocalTime time;
    private Boolean isAvailable;
    private String message;
}