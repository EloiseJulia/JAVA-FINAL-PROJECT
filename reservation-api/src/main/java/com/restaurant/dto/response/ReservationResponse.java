package com.restaurant.dto.response;

import com.restaurant.model.enums.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservationResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime reservationTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private String customerName;
    private String customerEmail;
    private Integer tableNumber;
    private String restaurantName;
    private LocalDateTime createdAt;
    
    // Private constructor for builder
    private ReservationResponse(Builder builder) {
        this.id = builder.id;
        this.reservationDate = builder.reservationDate;
        this.reservationTime = builder.reservationTime;
        this.numberOfGuests = builder.numberOfGuests;
        this.status = builder.status;
        this.customerName = builder.customerName;
        this.customerEmail = builder.customerEmail;
        this.tableNumber = builder.tableNumber;
        this.restaurantName = builder.restaurantName;
        this.createdAt = builder.createdAt;
    }
    
    // Getters only (immutable response)
    public Long getId() {
        return id;
    }
    
    public LocalDate getReservationDate() {
        return reservationDate;
    }
    
    public LocalTime getReservationTime() {
        return reservationTime;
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
    
    public String getCustomerEmail() {
        return customerEmail;
    }
    
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public String getRestaurantName() {
        return restaurantName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    // Static builder class
    public static class Builder {
        private Long id;
        private LocalDate reservationDate;
        private LocalTime reservationTime;
        private Integer numberOfGuests;
        private ReservationStatus status;
        private String customerName;
        private String customerEmail;
        private Integer tableNumber;
        private String restaurantName;
        private LocalDateTime createdAt;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder reservationDate(LocalDate reservationDate) {
            this.reservationDate = reservationDate;
            return this;
        }
        
        public Builder reservationTime(LocalTime reservationTime) {
            this.reservationTime = reservationTime;
            return this;
        }
        
        public Builder numberOfGuests(Integer numberOfGuests) {
            this.numberOfGuests = numberOfGuests;
            return this;
        }
        
        public Builder status(ReservationStatus status) {
            this.status = status;
            return this;
        }
        
        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }
        
        public Builder customerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
            return this;
        }
        
        public Builder tableNumber(Integer tableNumber) {
            this.tableNumber = tableNumber;
            return this;
        }
        
        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public ReservationResponse build() {
            return new ReservationResponse(this);
        }
    }
    
    // Static factory method for builder
    public static Builder builder() {
        return new Builder();
    }
}