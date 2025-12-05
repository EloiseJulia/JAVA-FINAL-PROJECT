package com.restaurant.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

import com.restaurant.model.ReservationStatus;

public class ReservationResponse {
    private Long id;
    private Long customerId;
    private Long tableId;
    private LocalDate date;
    private LocalTime startTime;
    private Integer guests;
    private ReservationStatus status;

    // Constructors
    public ReservationResponse() {}

    public ReservationResponse(Long id, Long customerId, Long tableId, LocalDate date, LocalTime startTime, Integer guests, ReservationStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.tableId = tableId;
        this.date = date;
        this.startTime = startTime;
        this.guests = guests;
        this.status = status;
    }

    // Getters/Setters (完整添加)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public Integer getGuests() { return guests; }
    public void setGuests(Integer guests) { this.guests = guests; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}