package com.restaurant.restaurant_api.dto.response.restaurant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatingHoursResponse {
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Set<String> daysOpen;
}