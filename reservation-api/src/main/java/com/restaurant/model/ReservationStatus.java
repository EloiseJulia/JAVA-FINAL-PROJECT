package com.restaurant.model;

public enum ReservationStatus {
    PENDING,        // 用户已经提交但未确认
    CONFIRMED,      // 餐厅已确认
    ACTIVE,         // 顾客正在用餐
    COMPLETED,      // 订单已完成
    CANCELLED       // 订单取消
}


