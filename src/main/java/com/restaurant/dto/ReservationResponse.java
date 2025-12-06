package com.restaurant.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class  ReservationResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime reservationTime;
    private int numberOfGuests;
    private String status;
    private String customerName;
    private String customerPhone;
    private String restaurantName;
    private String tableNumber;
    private int tableCapacity;
}