package com._3.demoreservation_api.dto;

import com._3.demoreservation_api.model.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private String customerName;
    private Integer tableNumber;

    public ReservationResponse(Long id, LocalDateTime startDateTime, LocalDateTime endDateTime, Integer numberOfGuests, ReservationStatus status, String customerName, Integer tableNumber) {
        this.id = id;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customerName = customerName;
        this.tableNumber = tableNumber;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }
}