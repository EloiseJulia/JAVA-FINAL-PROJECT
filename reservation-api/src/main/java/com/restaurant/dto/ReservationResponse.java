package com.restaurant.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        Long restaurantId,
        String restaurantName,
        Long customerId,
        String customerName,
        Integer tableNumber,
        LocalDate date,
        LocalTime time,
        Integer guestCount,
        String status
) {}
