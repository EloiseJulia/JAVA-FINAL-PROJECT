package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.restaurant.reservation_api.model.enums.ReservationStatus;

public class ReservationResponse {
    
    private Long id;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reservationDate;
    
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;
    
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;
    
    private Integer numberOfGuests;
    private ReservationStatus status;
    private CustomerSummary customer;
    private TableSummary table;
    private RestaurantSummary restaurant;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    public ReservationResponse() {}
    
    public ReservationResponse(Long id, LocalDate reservationDate, LocalTime startTime,
                              LocalTime endTime, Integer numberOfGuests,
                              ReservationStatus status, CustomerSummary customer,
                              TableSummary table, RestaurantSummary restaurant,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customer = customer;
        this.table = table;
        this.restaurant = restaurant;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDate getReservationDate() {
        return reservationDate;
    }
    
    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }
    
    public LocalTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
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
    
    public CustomerSummary getCustomer() {
        return customer;
    }
    
    public void setCustomer(CustomerSummary customer) {
        this.customer = customer;
    }
    
    public TableSummary getTable() {
        return table;
    }
    
    public void setTable(TableSummary table) {
        this.table = table;
    }
    
    public RestaurantSummary getRestaurant() {
        return restaurant;
    }
    
    public void setRestaurant(RestaurantSummary restaurant) {
        this.restaurant = restaurant;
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
    
    public static class CustomerSummary {
        private Long id;
        private String name;
        private String email;
        
        public CustomerSummary() {}
        
        public CustomerSummary(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }
        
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
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
    }
    
    public static class TableSummary {
        private Long id;
        private String tableNumber;
        private Integer capacity;
        
        public TableSummary() {}
        
        public TableSummary(Long id, String tableNumber, Integer capacity) {
            this.id = id;
            this.tableNumber = tableNumber;
            this.capacity = capacity;
        }
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getTableNumber() {
            return tableNumber;
        }
        
        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }
        
        public Integer getCapacity() {
            return capacity;
        }
        
        public void setCapacity(Integer capacity) {
            this.capacity = capacity;
        }
    }
    
    public static class RestaurantSummary {
        private Long id;
        private String name;
        private String phoneNumber;
        
        public RestaurantSummary() {}
        
        public RestaurantSummary(Long id, String name, String phoneNumber) {
            this.id = id;
            this.name = name;
            this.phoneNumber = phoneNumber;
        }
        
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
        
        public String getPhoneNumber() {
            return phoneNumber;
        }
        
        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }
    }
}