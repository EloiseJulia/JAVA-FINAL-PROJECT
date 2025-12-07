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
     * Check if table is available for booking
     */
    public boolean isAvailableForBooking() {
        return this == AVAILABLE;
    }
    
    /**
     * Check if table is currently in use
     */
    public boolean isInUse() {
        return this == OCCUPIED || this == RESERVED;
    }
    
    @Override
    public String toString() {
        return description;
    }
}