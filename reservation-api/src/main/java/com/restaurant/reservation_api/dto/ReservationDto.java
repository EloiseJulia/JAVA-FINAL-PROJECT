package com.restaurant.reservation_api.dto;

import com.restaurant.reservation_api.model.ReservationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long tableId;
    private String restaurantName;
    private Integer tableNumber;
    private LocalDate date;
    private LocalTime time;
    private Integer numGuests;
    private ReservationStatus status;
}