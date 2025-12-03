package com.restaurant.reservation_api.entity;

public enum ReservationStatus {
    PENDING,    // 待确认
    CONFIRMED,  // 已确认
    CANCELLED,  // 已取消
    COMPLETED   // 已完成 (客人吃完饭了)
}