package com.restaurant.reservation.model;

public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED;

    public boolean isActive() {
        return this == PENDING || this == CONFIRMED;
    }

    public boolean canCancel() {
        return this == PENDING || this == CONFIRMED;
    }

    public boolean canComplete() {
        return this == CONFIRMED;
    }
}
