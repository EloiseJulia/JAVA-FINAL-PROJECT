package com.restaurant.model;

/**
 * Reservation status enumeration
 * Represents the possible states of a reservation
 */
public enum ReservationStatus {
    /**
     * Reservation is pending confirmation
     */
    PENDING,
    
    /**
     * Reservation has been confirmed
     */
    CONFIRMED,
    
    /**
     * Reservation has been cancelled
     */
    CANCELLED,
    
    /**
     * Reservation has been completed
     */
    COMPLETED
}

