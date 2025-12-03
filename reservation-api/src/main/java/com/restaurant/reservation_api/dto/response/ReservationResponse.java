package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Full response returned after creating or retrieving a reservation.
 * Contains all useful information for the frontend/mobile app.
 */
public record ReservationResponse(
        Long id,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        int guestCount,
        ReservationStatus status,

        // Table info (so frontend doesn't need extra call)
        Long tableId,
        int tableNumber,
        int tableCapacity,

        // Customer info
        Long customerId,
        String customerName,
        String customerPhone) {
}
