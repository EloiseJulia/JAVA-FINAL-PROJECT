// dto/response/ReservationResponse.java
package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    
    private Long id;
    private LocalDateTime reservationTime;
    private int numberOfGuests;
    private ReservationStatus status;
    private CustomerSummaryResponse customer;
    private TableSummaryResponse table;
    private RestaurantSummaryResponse restaurant;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) { 
        this.reservationTime = reservationTime; 
    }
    
    public int getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(int numberOfGuests) { 
        this.numberOfGuests = numberOfGuests; 
    }
    
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    
    public CustomerSummaryResponse getCustomer() { return customer; }
    public void setCustomer(CustomerSummaryResponse customer) { this.customer = customer; }
    
    public TableSummaryResponse getTable() { return table; }
    public void setTable(TableSummaryResponse table) { this.table = table; }
    
    public RestaurantSummaryResponse getRestaurant() { return restaurant; }
    public void setRestaurant(RestaurantSummaryResponse restaurant) { 
        this.restaurant = restaurant; 
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}