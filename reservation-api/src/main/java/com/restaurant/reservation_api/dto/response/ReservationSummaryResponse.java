package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ReservationSummaryResponse {
    private Long id;
    private String reservationCode;
    private String restaurantName;
    private String tableNumber;
    private LocalDate date;
    private String timeSlot;
    private Integer numberOfGuests;
    private ReservationStatus status;
}