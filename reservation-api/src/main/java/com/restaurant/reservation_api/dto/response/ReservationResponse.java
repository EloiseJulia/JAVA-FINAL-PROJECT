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

        // Table information
        Long tableId,
        int tableNumber, // ← 新增：桌号（比如 1、2、3）
        int tableCapacity, // ← 新增：桌子容量

        // Customer information
        Long customerId,
        String customerName,
        String customerPhone) {
}
