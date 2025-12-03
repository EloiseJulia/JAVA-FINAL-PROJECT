package com.restaurant.dto.response;

import com.restaurant.entity.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        LocalDate reservationDate,
        LocalTime reservationTime,
        int guestCount,
        ReservationStatus status,
        Long customerId,
        String customerName,
        Long tableId,
        String tableNumber) {
}