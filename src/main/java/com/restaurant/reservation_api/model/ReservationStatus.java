package com.restaurant.reservation_api.model;

// Enum to represent the various states of a reservation
public enum ReservationStatus {
    PENDING,    // Initial state when created
    CONFIRMED,  // Confirmed by the restaurant
    CANCELLED,  // Cancelled by customer or restaurant
    COMPLETED   // The dining event has finished
}