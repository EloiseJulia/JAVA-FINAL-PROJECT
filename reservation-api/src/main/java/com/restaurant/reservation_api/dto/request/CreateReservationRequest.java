package com.restaurant.reservation_api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
                Long customerId,
                Long tableId,
                LocalDate date,
                LocalTime startTime,
                Integer guestCount) {
}