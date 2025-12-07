package com.resturant.reservation_api.model.enums;

public enum ReservationStatus {
    
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled"),
    COMPLETED("Completed"),
    NO_SHOW("No Show");
    
    private final String description;
    
    ReservationStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if reservation is in active state
     */
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED;
    }
    
    /**
     * Check if reservation can be cancelled
     */
    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }
    
    /**
     * Check if reservation is completed
     */
    public boolean isCompleted() {
        return this == COMPLETED || this == NO_SHOW;
    }
    
    @Override
    public String toString() {
        return description;
    }
}