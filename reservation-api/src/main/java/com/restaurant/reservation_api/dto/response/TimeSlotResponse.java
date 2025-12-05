package com.restaurant.reservation_api.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;

public record TimeSlotResponse(
        @JsonFormat(pattern = "HH:mm") LocalTime startTime,

        @JsonFormat(pattern = "HH:mm") LocalTime endTime,

        Integer availableTables,
        String availabilityStatus) {
}