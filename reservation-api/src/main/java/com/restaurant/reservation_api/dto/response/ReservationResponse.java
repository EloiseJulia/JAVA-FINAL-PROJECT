package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import com.restaurant.reservation_api.enums.ReservationStatus;

public class ReservationResponse {
    private Long id;
    private String customerName;
    private String restaurantName;
    private String tableName;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private Integer guestCount;
    private ReservationStatus status;
    private String tableNumber;

    public ReservationResponse() {
    }

    public ReservationResponse(Long id, String customerName, String restaurantName, String tableName,
            LocalDate reservationDate, LocalTime startTime, Integer guestCount, ReservationStatus status,
            String tableNumber) {
        this.id = id;
        this.customerName = customerName;
        this.restaurantName = restaurantName;
        this.tableName = tableName;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.guestCount = guestCount;
        this.status = status;
        this.tableNumber = tableNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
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

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

}
