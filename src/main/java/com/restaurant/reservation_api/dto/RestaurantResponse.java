package com.restaurant.reservation_api.dto;

import java.time.LocalTime;

public class RestaurantResponse {
    
    private Integer restaurantId;
    private String restaurantName;
    private String restaurantAddress;
    private String restaurantPhone;
    private LocalTime openTime;
    private LocalTime closeTime;
    private Boolean isCrossDay;
    private int tableCount;
    
    // Constructors
    public RestaurantResponse() {}
    
    public RestaurantResponse(Integer restaurantId, String restaurantName, String restaurantAddress, 
                             String restaurantPhone, LocalTime openTime, LocalTime closeTime, int tableCount) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.restaurantAddress = restaurantAddress;
        this.restaurantPhone = restaurantPhone;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.isCrossDay = openTime.isAfter(closeTime);
        this.tableCount = tableCount;
    }
    
    // Getters and Setters
    public Integer getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Integer restaurantId) { this.restaurantId = restaurantId; }
    
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    
    public String getRestaurantAddress() { return restaurantAddress; }
    public void setRestaurantAddress(String restaurantAddress) { this.restaurantAddress = restaurantAddress; }
    
    public String getRestaurantPhone() { return restaurantPhone; }
    public void setRestaurantPhone(String restaurantPhone) { this.restaurantPhone = restaurantPhone; }
    
    public LocalTime getOpenTime() { return openTime; }
    public void setOpenTime(LocalTime openTime) { 
        this.openTime = openTime; 
        this.isCrossDay = openTime.isAfter(this.closeTime);
    }
    
    public LocalTime getCloseTime() { return closeTime; }
    public void setCloseTime(LocalTime closeTime) { 
        this.closeTime = closeTime; 
        this.isCrossDay = this.openTime.isAfter(closeTime);
    }
    
    public Boolean getIsCrossDay() { return isCrossDay; }
    public void setIsCrossDay(Boolean isCrossDay) { this.isCrossDay = isCrossDay; }
    
    public int getTableCount() { return tableCount; }
    public void setTableCount(int tableCount) { this.tableCount = tableCount; }
    
    @Override
    public String toString() {
        return "RestaurantResponse{" +
                "restaurantId=" + restaurantId +
                ", restaurantName='" + restaurantName + '\'' +
                ", restaurantAddress='" + restaurantAddress + '\'' +
                ", restaurantPhone='" + restaurantPhone + '\'' +
                ", openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", isCrossDay=" + isCrossDay +
                ", tableCount=" + tableCount +
                '}';
    }
}