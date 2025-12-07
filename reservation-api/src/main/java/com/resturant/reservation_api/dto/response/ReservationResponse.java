package com.resturant.reservation_api.dto.response;

import com.resturant.reservation_api.model.enums.ReservationStatus;

import java.time.LocalDateTime;

// Reservation response
public class ReservationResponse {
    
    private Long id;
    private LocalDateTime reservationTime;
    private int partySize;
    private ReservationStatus status;
    private String specialRequests;
    private String customerName;
    private String customerPhone;
    private String restaurantName;
    private int tableNumber;
    private LocalDateTime createdAt;
    
    // Constructors
    
    public ReservationResponse() {
    }
    
    public ReservationResponse(Long id, LocalDateTime reservationTime, int partySize,
                              ReservationStatus status, String specialRequests,
                              String customerName, String customerPhone, String restaurantName,
                              int tableNumber, LocalDateTime createdAt) {
        this.id = id;
        this.reservationTime = reservationTime;
        this.partySize = partySize;
        this.status = status;
        this.specialRequests = specialRequests;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.restaurantName = restaurantName;
        this.tableNumber = tableNumber;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDateTime getReservationTime() {
        return reservationTime;
    }
    
    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }
    
    public int getPartySize() {
        return partySize;
    }
    
    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }
    
    public ReservationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public String getCustomerPhone() {
        return customerPhone;
    }
    
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }
    
    public String getRestaurantName() {
        return restaurantName;
    }
    
    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }
    
    public int getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
