package com.restaurant.model;

public enum ReservationStatus {
    // Reservation is newly created
    PENDING,
    // Reservation confirmed by the restaurant
    CONFIRMED,
    // Reservation was cancelled
    CANCELLED,
    // Reservation time has passed and service was rendered
    COMPLETED
}