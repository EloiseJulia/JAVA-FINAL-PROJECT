package com.restaurant.model;

public enum ReservationStatus {
    PENDING,        // User submitted but not confirmed
    CONFIRMED,      // Restaurant confirmed
    ACTIVE,         // Customer dining
    COMPLETED,      // Reservation completed
    CANCELLED       // Reservation cancelled
}


