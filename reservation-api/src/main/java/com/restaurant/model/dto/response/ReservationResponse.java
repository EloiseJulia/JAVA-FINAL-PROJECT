package com.restaurant.model.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

import com.restaurant.model.entity.Reservation;
import com.restaurant.model.enums.ReservationStatus;

public class ReservationResponse {
    private Long id;
    private Long customerId;
    private Long tableId;  // 保持tableId，但来源更新
    private LocalDate date;
    private LocalTime startTime;
    private Integer numberOfGuests;
    private ReservationStatus status;

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.customerId = reservation.getCustomer().getId();
        this.tableId = reservation.getRestaurantTable().getId();  // 更新getRestaurantTable
        this.date = reservation.getDate();
        this.startTime = reservation.getStartTime();
        this.numberOfGuests = reservation.getNumberOfGuests();
        this.status = reservation.getStatus();
    }

    // Getters
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public Long getTableId() { return tableId; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public Integer getNumberOfGuests() { return numberOfGuests; }
    public ReservationStatus getStatus() { return status; }
}