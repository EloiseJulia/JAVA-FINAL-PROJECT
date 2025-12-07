package com.restaurant.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.restaurant.model.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        String restaurantName,
        String tableNumber,
        String customerName,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate reservationDate,
        @JsonFormat(pattern = "HH:mm")
        LocalTime reservationTime,
        Integer numberOfGuests,
        ReservationStatus status,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime updatedAt
) {
}

