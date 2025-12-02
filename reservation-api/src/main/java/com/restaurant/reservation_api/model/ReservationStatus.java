package com.restaurant.reservation_api.model;

/**
 * Possible statuses for a reservation
 */
public enum ReservationStatus {
    PENDING, // Customer requested, not yet confirmed
    CONFIRMED, // Reservation accepted and locked
    CANCELLED, // Customer or restaurant cancelled
    COMPLETED // Customer finished dining
}
