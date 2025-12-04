package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.entity.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private Long tableId;
    private Long customerId;
    private int guests;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationStatus status;

    public ReservationResponse() {
    }

    public ReservationResponse(Long id, Long tableId, Long customerId, int guests, LocalDateTime startTime,
            LocalDateTime endTime, ReservationStatus status) {
        this.id = id;
        this.tableId = tableId;
        this.customerId = customerId;
        this.guests = guests;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getTableId() {
        return tableId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public int getGuests() {
        return guests;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
