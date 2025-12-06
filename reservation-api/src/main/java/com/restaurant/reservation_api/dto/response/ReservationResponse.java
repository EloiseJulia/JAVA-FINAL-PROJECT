package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.enums.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationResponse {
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Integer partySize;
    private ReservationStatus status;
    private String customerName;
    private Integer tableNumber;

    public ReservationResponse() {
    }

    public ReservationResponse(Long id, LocalDate date, LocalTime time, Integer partySize,
            ReservationStatus status, String customerName, Integer tableNumber) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.partySize = partySize;
        this.status = status;
        this.customerName = customerName;
        this.tableNumber = tableNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Integer getPartySize() {
        return partySize;
    }

    public void setPartySize(Integer partySize) {
        this.partySize = partySize;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }
}