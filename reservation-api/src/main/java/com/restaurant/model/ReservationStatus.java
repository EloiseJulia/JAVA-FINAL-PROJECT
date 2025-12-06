package com.restaurant.model;

/**
 * Enum representing the possible statuses of a reservation.
 * 
 * Status flow:
 * PENDING -> CONFIRMED -> COMPLETED
 * PENDING -> CANCELLED
 * CONFIRMED -> CANCELLED
 */
public enum ReservationStatus {
    
    /** Initial status when reservation is created */
    PENDING,
    
    /** Reservation has been confirmed by the restaurant */
    CONFIRMED,
    
    /** Reservation has been completed (customer has dined) */
    COMPLETED,
    
    /** Reservation has been cancelled */
    CANCELLED
}
