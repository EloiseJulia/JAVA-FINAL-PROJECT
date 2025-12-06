package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {
    private final Long id;
    private final String name;
    private final String address;
    private final String phone;
    private final LocalTime openingTime;
    private final LocalTime closingTime;
    private final List<TableResponse> tables;
    
    private RestaurantResponse(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.address = builder.address;
        this.phone = builder.phone;
        this.openingTime = builder.openingTime;
        this.closingTime = builder.closingTime;
        this.tables = builder.tables;
    }
    
    // Getters
    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getAddress() {
        return address;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public LocalTime getOpeningTime() {
        return openingTime;
    }
    
    public LocalTime getClosingTime() {
        return closingTime;
    }
    
    public List<TableResponse> getTables() {
        return tables;
    }
    
    // Builder
    public static class Builder {
        private Long id;
        private String name;
        private String address;
        private String phone;
        private LocalTime openingTime;
        private LocalTime closingTime;
        private List<TableResponse> tables;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Builder address(String address) {
            this.address = address;
            return this;
        }
        
        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }
        
        public Builder openingTime(LocalTime openingTime) {
            this.openingTime = openingTime;
            return this;
        }
        
        public Builder closingTime(LocalTime closingTime) {
            this.closingTime = closingTime;
            return this;
        }
        
        public Builder tables(List<TableResponse> tables) {
            this.tables = tables;
            return this;
        }
        
        public RestaurantResponse build() {
            return new RestaurantResponse(this);
        }
    }
    
    public static Builder builder() {
        return new Builder();
    }
}