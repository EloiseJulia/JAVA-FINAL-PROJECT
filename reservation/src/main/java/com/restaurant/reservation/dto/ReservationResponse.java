package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationResponse {

    private Long id;
    private Long customerId;
    private Long tableId;
    private LocalDate date;
    private LocalTime time;
    private Integer guests;
    private ReservationStatus status;
    private String restaurantName; // 方便用户查看是哪个餐厅

    public ReservationResponse() {
    }

    // 从 Entity 转换的构造函数
    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.customerId = reservation.getCustomer().getId();
        this.tableId = reservation.getTable().getId();
        this.date = reservation.getReservationDate();
        this.time = reservation.getReservationTime();
        this.guests = reservation.getGuestCount();
        this.status = reservation.getStatus();
        // 跨关联关系获取餐厅名称
        this.restaurantName = reservation.getTable().getRestaurant().getName();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Integer getGuests() {
        return guests;
    }

    public void setGuests(Integer guests) {
        this.guests = guests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }
}