package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;

import lombok.Data;

@Data
public class TimeSlotResponse {
    private Long id;
    private LocalTime startTime;
    private Integer durationMinutes;
    private String label;
}