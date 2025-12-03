package com.restaurant.reservation_api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservationResponse {
    private Long id;
    private LocalDateTime createdAt;
    private LocalDate reservedDate;
    private LocalTime reservedTime;
    private Integer durationMinutes;
    private Integer numberOfGuests;
    private String status;

    public ReservationResponse() {

    }

    public ReservationResponse(Long id, LocalDateTime createdAt, LocalDate reservedDate, LocalTime reservedTime,
            Integer durationMinutes, Integer numberOfGuests, String status) {
        this.id = id;
        this.createdAt = createdAt;
        this.reservedDate = reservedDate;
        this.reservedTime = reservedTime;
        this.durationMinutes = durationMinutes;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getReservedDate() {
        return reservedDate;
    }

    public void setReservedDate(LocalDate reservedDate) {
        this.reservedDate = reservedDate;
    }

    public LocalTime getReservedTime() {
        return reservedTime;
    }

    public void setReservedTime(LocalTime reservedTime) {
        this.reservedTime = reservedTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
