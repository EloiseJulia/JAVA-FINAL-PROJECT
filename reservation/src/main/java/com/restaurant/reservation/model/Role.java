package com.restaurant.reservation.model;

public enum Role {
    USER,
    ADMIN;

    public String nameWithoutPrefix() {
        return this.name();
    }
}
