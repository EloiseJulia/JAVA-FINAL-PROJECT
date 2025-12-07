package com.restaurant.reservationapi.dto.response;

import com.restaurant.reservationapi.model.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponseDTO(
        Long id,
        Long customerId,
        Long tableId,
        LocalDateTime reservationTime,
        LocalDateTime reservationEndTime,
        int numGuests,
        int durationMinutes,
        ReservationStatus status) {
}
