package com.restaurant.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public class CreateReservationRequest {
    
    @NotNull
    @Future(message = "Reservation date must be in the future")
    private LocalDate reservationDate;
    
    @NotNull
    private LocalTime reservationTime;
    
    @Min(value = 1, message = "Party size must be at least 1")
    private int partySize;
    
    @NotNull
    private Long customerId;
    
    @NotNull
    private Long tableId;
    
    public CreateReservationRequest() {
    }
    
    public CreateReservationRequest(LocalDate reservationDate, LocalTime reservationTime, 
                                   int partySize, Long customerId, Long tableId) {
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.partySize = partySize;
        this.customerId = customerId;
        this.tableId = tableId;
    }
    
    public LocalDate getReservationDate() {
        return reservationDate;
    }
    
    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }
    
    public LocalTime getReservationTime() {
        return reservationTime;
    }
    
    public void setReservationTime(LocalTime reservationTime) {
        this.reservationTime = reservationTime;
    }
    
    public int getPartySize() {
        return partySize;
    }
    
    public void setPartySize(int partySize) {
        this.partySize = partySize;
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
}
