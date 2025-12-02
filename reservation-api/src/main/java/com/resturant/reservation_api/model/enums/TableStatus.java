package com.resturant.reservation_api.model.enums;

public enum TableStatus {
    
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    RESERVED("Reserved"),
    MAINTENANCE("Maintenance");
    
    private final String description;
    
    TableStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 检查餐桌是否可以预订
     */
    public boolean isAvailableForBooking() {
        return this == AVAILABLE;
    }
    
    /**
     * 检查餐桌是否在使用中
     */
    public boolean isInUse() {
        return this == OCCUPIED || this == RESERVED;
    }
    
    @Override
    public String toString() {
        return description;
    }
}