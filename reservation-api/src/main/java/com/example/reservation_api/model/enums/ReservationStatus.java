package com.example.reservation_api.model.enums;

// Reservation 状态流: PENDING -> CONFIRMED -> COMPLETED 或 CANCELLED
public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}