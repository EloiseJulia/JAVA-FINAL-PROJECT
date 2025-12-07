package com.restaurant.dto.response;

import java.time.LocalDate;

public record ReservationResponse(Long id, LocalDate date, String timeSlot, int guests, String status, Long tableId) {
}