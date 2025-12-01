package com.restaurant.reservation.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservationResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private int partySize;
    private String status;
    private CustomerResponse customer;
    private TableResponse table;
    private LocalDateTime createdAt;

    public ReservationResponse(Long id,
                               LocalDate reservationDate,
                               LocalTime startTime,
                               int partySize,
                               String status,
                               CustomerResponse customer,
                               TableResponse table,
                               LocalDateTime createdAt) {
        this.id = id;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.partySize = partySize;
        this.status = status;
        this.customer = customer;
        this.table = table;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getPartySize() {
        return partySize;
    }

    public String getStatus() {
        return status;
    }

    public CustomerResponse getCustomer() {
        return customer;
    }

    public TableResponse getTable() {
        return table;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
