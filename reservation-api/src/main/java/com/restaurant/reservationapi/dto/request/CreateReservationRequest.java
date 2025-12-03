package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateReservationRequest {

    @NotNull(message = "Customer ID is required.")
    @Min(value = 1, message = "Customer ID must be a positive number.")
    private Long customerId;

    @NotNull(message = "Table ID is required.")
    @Min(value = 1, message = "Table ID must be a positive number.")
    private Long tableId;

    @NotNull(message = "Start time is required.")
    // 强制执行业务规则 4: Cannot book for dates/times in the past
    @Future(message = "Reservation time must be in the future.")
    private LocalDateTime startTime;

    @Min(value = 1, message = "Party size must be at least 1.")
    private int partySize;

    // Constructors
    public CreateReservationRequest() {
    }

    public CreateReservationRequest(Long customerId, Long tableId, LocalDateTime startTime, int partySize) {
        this.customerId = customerId;
        this.tableId = tableId;
        this.startTime = startTime;
        this.partySize = partySize;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public int getPartySize() {
        return partySize;
    }

    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }
}