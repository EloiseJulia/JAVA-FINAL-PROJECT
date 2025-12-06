package com.restaurant.dto.response;

import java.time.LocalDate;
import lombok.Builder;

@Builder
public record ReservationResponse(
        Long id,
        LocalDate reservationDate,
        String timeSlotText, // 如 "18:00-20:00"
        int guestCount,
        String status,
        Long customerId,
        String customerName,
        Long tableId,
        int tableNumber) {
}