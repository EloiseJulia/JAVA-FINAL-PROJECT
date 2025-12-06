package com.restaurant.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateReservationRequest {
    private LocalDate reservationDate;
    private LocalTime reservationTime;
    private int numberOfGuests;
    private Long customerId;
    private Long tableId;
}