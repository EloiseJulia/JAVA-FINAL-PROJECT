package com.restaurant.reservation_api.model;

/**
 * Enum representing the status of a reservation
 */
public enum ReservationStatus {
    /**
     * Reservation is pending (initial state)
     */
    PENDING,

    /**
     * Reservation has been confirmed
     */
    CONFIRMED,

    /**
     * Reservation has been completed
     */
    COMPLETED,

    /**
     * Reservation has been cancelled
     */
    CANCELLED
}
