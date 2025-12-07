package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

import com.restaurant.reservation_api.model.ReservationModel.ReservationStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationResponse {
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Integer guestCount;
    private ReservationStatus status;
    private TableResponse table;
    private CustomerResponse customer;
}
