package com.restaurant.dto.response;

import java.time.LocalTime;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private LocalTime openingTime;
    private LocalTime closingTime;
    
    // Constructors
    public RestaurantResponse() {}
    
    public RestaurantResponse(Long id, String name, String address, 
                             String phoneNumber, LocalTime openingTime, LocalTime closingTime) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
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
}