package com.restaurant.model.entity;

/**
 * 预订状态枚举
 */
public enum ReservationStatus {
    PENDING, // 待确认
    CONFIRMED, // 已确认
    CANCELLED, // 已取消
    COMPLETED // 已完成
}