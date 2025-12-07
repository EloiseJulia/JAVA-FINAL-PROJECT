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

    public ReservationResponse() {
    }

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