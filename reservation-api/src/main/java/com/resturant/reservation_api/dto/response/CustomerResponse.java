package com.resturant.reservation_api.dto.response;

// Customer response
public class CustomerResponse {
    
    private Long id;
    private String name;
    private String phone;
    private String email;
    private int activeReservationCount;
    private int totalReservationCount;
    
    // Constructors
    
    public CustomerResponse() {
    }
    
    public CustomerResponse(Long id, String name, String phone, String email,
                           int activeReservationCount, int totalReservationCount) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.activeReservationCount = activeReservationCount;
        this.totalReservationCount = totalReservationCount;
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
    
    public int getActiveReservationCount() {
        return activeReservationCount;
    }
    
    public void setActiveReservationCount(int activeReservationCount) {
        this.activeReservationCount = activeReservationCount;
    }
    
    public int getTotalReservationCount() {
        return totalReservationCount;
    }
    
    public void setTotalReservationCount(int totalReservationCount) {
        this.totalReservationCount = totalReservationCount;
    }
}
