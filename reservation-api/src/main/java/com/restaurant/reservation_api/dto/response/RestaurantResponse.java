package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;

/**
 * Response DTO for restaurant data.
 * Single responsibility: only carries restaurant information.
 */
public class RestaurantResponse {
    
    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Integer totalTables;
    private Boolean isOpenNow;
    
    public RestaurantResponse() {}
    
    public RestaurantResponse(Long id, String name, String address, String phone,
                             LocalTime openingTime, LocalTime closingTime,
                             Integer totalTables, Boolean isOpenNow) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.totalTables = totalTables;
        this.isOpenNow = isOpenNow;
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
    
    public Integer getTotalTables() { 
        return totalTables; 
    }
    
    public Boolean getIsOpenNow() { 
        return isOpenNow; 
    }
    
    // Setters
    public void setId(Long id) { 
        this.id = id; 
    }

    public void setName(String name) { 
        this.name = name; 
    }

    public void setAddress(String address) { 
        this.address = address; 
    }

    public void setPhone(String phone) { 
        this.phone = phone; 
    }

    public void setOpeningTime(LocalTime openingTime) { 
        this.openingTime = openingTime; 
    }

    public void setClosingTime(LocalTime closingTime) { 
        this.closingTime = closingTime; 
    }

    public void setTotalTables(Integer totalTables) { 
        this.totalTables = totalTables; 
    }
    
    public void setIsOpenNow(Boolean isOpenNow) { 
        this.isOpenNow = isOpenNow; 
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Long id;
        private String name;
        private String address;
        private String phone;
        private LocalTime openingTime;
        private LocalTime closingTime;
        private Integer totalTables;
        private Boolean isOpenNow;
        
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
        
        public Builder totalTables(Integer totalTables) {
            this.totalTables = totalTables;
            return this;
        }
        
        public Builder isOpenNow(Boolean isOpenNow) {
            this.isOpenNow = isOpenNow;
            return this;
        }
        
        public RestaurantResponse build() {
            return new RestaurantResponse(id, name, address, phone, openingTime, 
                                         closingTime, totalTables, isOpenNow);
        }
    }
}