package com.restaurant.reservationapi.dto.response;

import java.time.LocalDateTime;

public class ReservationResponse {

    private Long reservationId;
    private Long customerId;
    private Long tableId;
    private LocalDateTime startTime;
    private LocalDateTime endTime; // Estimated end time
    private int partySize;
    private String status; // Use String to represent ReservationStatus enum values
    private String restaurantName;

    // Constructors
    public ReservationResponse() {
    }

    public ReservationResponse(Long reservationId, Long customerId, Long tableId, LocalDateTime startTime,
            LocalDateTime endTime, int partySize, String status, String restaurantName) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.tableId = tableId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.partySize = partySize;
        this.status = status;
        this.restaurantName = restaurantName;
    }

    // Getters and Setters
    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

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

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getPartySize() {
        return partySize;
    }

    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }
}