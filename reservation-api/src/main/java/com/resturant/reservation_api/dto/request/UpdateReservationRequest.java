package com.resturant.reservation_api.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Update reservation request
public class UpdateReservationRequest {
    
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;
    
    @Min(value = 1, message = "Party size must be at least 1")
    @Max(value = 20, message = "Party size must not exceed 20")
    private Integer partySize;
    
    @Size(max = 500, message = "Special requests must not exceed 500 characters")
    private String specialRequests;
    
    // Constructors
    
    public UpdateReservationRequest() {
    }
    
    // Getters and Setters
    
    public LocalDateTime getReservationTime() {
        return reservationTime;
    }
    
    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }
    
    public Integer getPartySize() {
        return partySize;
    }
    
    public void setPartySize(Integer partySize) {
        this.partySize = partySize;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
}
