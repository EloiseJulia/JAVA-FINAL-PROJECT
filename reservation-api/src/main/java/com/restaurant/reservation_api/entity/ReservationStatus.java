package com.restaurant.reservation_api.entity;

public enum ReservationStatus {
    PENDING,    // 待确认 (或者刚创建)
    CONFIRMED,  // 已确认
    CANCELLED   // 已取消
}