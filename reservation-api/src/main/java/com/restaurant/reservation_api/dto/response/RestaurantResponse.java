package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

public class RestaurantResponse {
    
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    
    @JsonFormat(pattern = "HH:mm")
    private LocalTime openingTime;
    
    @JsonFormat(pattern = "HH:mm")
    private LocalTime closingTime;
    
    private List<TableResponse> tables;
    
    public RestaurantResponse() {}
    
    public RestaurantResponse(Long id, String name, String address, String phoneNumber,
                             LocalTime openingTime, LocalTime closingTime,
                             List<TableResponse> tables) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.tables = tables;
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
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public LocalTime getOpeningTime() {
        return openingTime;
    }
    
    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }
    
    public LocalTime getClosingTime() {
        return closingTime;
    }
    
    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
    
    public List<TableResponse> getTables() {
        return tables;
    }
    
    public void setTables(List<TableResponse> tables) {
        this.tables = tables;
    }
    
    public static class TableResponse {
        private Long id;
        private String tableNumber;
        private Integer capacity;
        
        public TableResponse() {}
        
        public TableResponse(Long id, String tableNumber, Integer capacity) {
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
}