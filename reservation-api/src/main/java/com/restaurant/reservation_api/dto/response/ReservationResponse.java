package com.restaurant.reservation_api.dto.response;

public record ReservationResponse(
        Long id,
        String reservationDate,
        String reservationTime,
        Integer numberOfGuests,
        String status,
        CustomerResponse customer,
        TableResponse table,
        String createdAt,
        String updatedAt) {
}