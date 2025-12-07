package com.restaurant.restaurant_api.dto.request.reservation;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReservationQueryRequest {
    private Long restaurantId;
    private Long tableId;
    private Long customerId;
    private LocalDate reservationDate;
    private String status;
}