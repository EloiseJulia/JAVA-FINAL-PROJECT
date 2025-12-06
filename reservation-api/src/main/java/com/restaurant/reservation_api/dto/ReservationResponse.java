package com.restaurant.reservation_api.dto;

import com.restaurant.reservation_api.entity.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private String restaurantName;
    private String customerName;
    private Integer tableNumber;
    private LocalDateTime reservationTime;
    private Integer guestCount;
    private ReservationStatus status;

    // --- 构造函数 (Constructor) ---
    // 这个全参数构造函数是为了方便我们在 Service 层快速创建对象
    public ReservationResponse(Long id, String restaurantName, String customerName,
            Integer tableNumber, LocalDateTime reservationTime,
            Integer guestCount, ReservationStatus status) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.customerName = customerName;
        this.tableNumber = tableNumber;
        this.reservationTime = reservationTime;
        this.guestCount = guestCount;
        this.status = status;
    }

    // --- 空构造函数 (No-args Constructor) ---
    // 很多框架（如 Jackson）需要一个空构造函数来初始化对象，保留它是个好习惯。
    public ReservationResponse() {
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(Integer guestCount) {
        this.guestCount = guestCount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}