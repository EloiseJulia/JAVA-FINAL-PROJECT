package com.resturant.reservation_api.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

// Create reservation request
public class CreateReservationRequest {
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
    
    // Optional - If empty, table will be automatically assigned
    private Long tableId;
    
    @NotNull(message = "Reservation time is required")
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;
    
    @NotNull(message = "Party size is required")
    @Min(value = 1, message = "Party size must be at least 1")
    @Max(value = 20, message = "Party size must not exceed 20")
    private Integer partySize;
    
    @Size(max = 500, message = "Special requests must not exceed 500 characters")
    private String specialRequests;
    
    // Constructors
    
    public CreateReservationRequest() {
    }
    
    public CreateReservationRequest(Long customerId, Long restaurantId, Long tableId,
                                    LocalDateTime reservationTime, Integer partySize, 
                                    String specialRequests) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.tableId = tableId;
        this.reservationTime = reservationTime;
        this.partySize = partySize;
        this.specialRequests = specialRequests;
    }
    
    // Getters and Setters
    
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public Long getRestaurantId() {
        return restaurantId;
    }
    
    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
    
    public Long getTableId() {
        return tableId;
    }
    
    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }
    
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
