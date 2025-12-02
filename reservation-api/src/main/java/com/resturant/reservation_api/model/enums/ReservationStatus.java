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
     * 检查预订是否处于活跃状态
     */
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED;
    }
    
    /**
     * 检查预订是否可以取消
     */
    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }
    
    /**
     * 检查预订是否已完成
     */
    public boolean isCompleted() {
        return this == COMPLETED || this == NO_SHOW;
    }
    
    @Override
    public String toString() {
        return description;
    }
}