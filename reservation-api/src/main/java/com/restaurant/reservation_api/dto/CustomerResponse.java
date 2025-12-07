// File: src/main/java/com/restaurant/reservation_api/dto/CustomerResponse.java
package com.restaurant.reservation_api.dto;

import java.util.List;

public class CustomerResponse {
    
    private Long id;
    private String name;
    private String phone;
    private String email;
    private List<ReservationSummary> reservations;
    
    // Constructors
    public CustomerResponse() {}
    
    public CustomerResponse(Long id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public List<ReservationSummary> getReservations() {
        return reservations;
    }
    
    public void setReservations(List<ReservationSummary> reservations) {
        this.reservations = reservations;
    }
    
    // Inner class for reservation summary
    public static class ReservationSummary {
        private Long id;
        private String reservationTime;
        private String status;
        private String restaurantName;
        private Integer guests;
        
        // Getters and Setters
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getReservationTime() {
            return reservationTime;
        }
        
        public void setReservationTime(String reservationTime) {
            this.reservationTime = reservationTime;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public String getRestaurantName() {
            return restaurantName;
        }
        
        public void setRestaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
        }
        
        public Integer getGuests() {
            return guests;
        }
        
        public void setGuests(Integer guests) {
            this.guests = guests;
        }
    }
}