package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int numberOfGuests;
    private ReservationStatus status;

    // Nested DTOs
    private CustomerSummaryResponse customer;
    private TableSummaryResponse table;

    // Getters
    public Long getId() {
        return id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public CustomerSummaryResponse getCustomer() {
        return customer;
    }

    public TableSummaryResponse getTable() {
        return table;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public void setCustomer(CustomerSummaryResponse customer) {
        this.customer = customer;
    }

    public void setTable(TableSummaryResponse table) {
        this.table = table;
    }
}