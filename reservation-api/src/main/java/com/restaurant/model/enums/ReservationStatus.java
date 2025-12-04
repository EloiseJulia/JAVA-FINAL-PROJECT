package com.restaurant.model.enums;

public enum ReservationStatus {
    /**
     * Reservation is created but not yet confirmed
     * Can be: confirmed, cancelled
     */
    PENDING("Pending", "Reservation is awaiting confirmation"),
    
    /**
     * Reservation is confirmed by restaurant
     * Can be: completed, cancelled
     */
    CONFIRMED("Confirmed", "Reservation has been confirmed"),
    
    /**
     * Reservation was cancelled (by customer or restaurant)
     * Final state
     */
    CANCELLED("Cancelled", "Reservation has been cancelled"),
    
    /**
     * Reservation was completed (customers visited)
     * Final state
     */
    COMPLETED("Completed", "Reservation has been completed");
    
    private final String displayName;
    private final String description;
    
    ReservationStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if status is active (not cancelled or completed)
     */
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED;
    }
    
    /**
     * Check if status is final (cancelled or completed)
     */
    public boolean isFinal() {
        return this == CANCELLED || this == COMPLETED;
    }
    
    /**
     * Get valid next statuses from current status
     */
    public ReservationStatus[] getValidTransitions() {
        switch (this) {
            case PENDING:
                return new ReservationStatus[]{CONFIRMED, CANCELLED};
            case CONFIRMED:
                return new ReservationStatus[]{COMPLETED, CANCELLED};
            case CANCELLED:
            case COMPLETED:
                return new ReservationStatus[]{}; // No transitions from final states
            default:
                throw new IllegalStateException("Unknown status: " + this);
        }
    }
    
    /**
     * Check if transition to target status is valid
     */
    public boolean canTransitionTo(ReservationStatus target) {
        for (ReservationStatus validStatus : getValidTransitions()) {
            if (validStatus == target) {
                return true;
            }
        }
        return false;
    }
}