package com.resturant.reservation_api.dto.response;

import java.time.LocalTime;

// Restaurant details response
public class RestaurantResponse {
    
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String description;
    private int capacity;
    private LocalTime openTime;
    private LocalTime closeTime;
    private int tableCount;
    
    // Constructors
    
    public RestaurantResponse() {
    }
    
    public RestaurantResponse(Long id, String name, String address, String phone, String description,
                             int capacity, LocalTime openTime, LocalTime closeTime, int tableCount) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.description = description;
        this.capacity = capacity;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.tableCount = tableCount;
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
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public LocalTime getOpenTime() {
        return openTime;
    }
    
    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }
    
    public LocalTime getCloseTime() {
        return closeTime;
    }
    
    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }
    
    public int getTableCount() {
        return tableCount;
    }
    
    public void setTableCount(int tableCount) {
        this.tableCount = tableCount;
    }
}
