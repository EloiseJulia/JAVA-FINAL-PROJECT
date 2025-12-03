package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;
import java.time.LocalDateTime;

/**
 * DTO for reservation response
 */
public class ReservationResponse {

    private Long id;
    private LocalDateTime reservationDateTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private Long customerId;
    private Long tableId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ReservationResponse() {
    }

    public ReservationResponse(Long id, LocalDateTime reservationDateTime, Integer numberOfGuests,
            ReservationStatus status, Long customerId, Long tableId,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.reservationDateTime = reservationDateTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customerId = customerId;
        this.tableId = tableId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getReservationDateTime() {
        return reservationDateTime;
    }

    public void setReservationDateTime(LocalDateTime reservationDateTime) {
        this.reservationDateTime = reservationDateTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
