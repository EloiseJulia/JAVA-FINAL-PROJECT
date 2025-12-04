package com.restaurant.reservation_api.dto;

import java.time.LocalTime;

public class RestaurantResponse {
    
    private Long id;
    private String name;
    private String address;
    private String city;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private int tableCount;
    
    // Constructors
    public RestaurantResponse() {}
    
    public RestaurantResponse(Long id, String name, String address, String city, 
                             LocalTime openingTime, LocalTime closingTime, int tableCount) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.tableCount = tableCount;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public LocalTime getOpeningTime() { return openingTime; }
    public void setOpeningTime(LocalTime openingTime) { this.openingTime = openingTime; }
    
    public LocalTime getClosingTime() { return closingTime; }
    public void setClosingTime(LocalTime closingTime) { this.closingTime = closingTime; }
    
    public int getTableCount() { return tableCount; }
    public void setTableCount(int tableCount) { this.tableCount = tableCount; }
    
    @Override
    public String toString() {
        return "RestaurantResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", openingTime=" + openingTime +
                ", closingTime=" + closingTime +
                ", tableCount=" + tableCount +
                '}';
    }
}