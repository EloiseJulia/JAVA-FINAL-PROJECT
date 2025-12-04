package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationResponse {
    private Long id;
    private Long customerId;
    private Long restaurantId;
    private Long tableId;
    private String restaurantName;
    private LocalDate date;
    private LocalTime time;
    private Integer numGuests;

    private ReservationStatus status;
}