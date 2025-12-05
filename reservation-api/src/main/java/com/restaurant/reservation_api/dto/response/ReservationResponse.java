package com.restaurant.reservation_api.dto.response;

import java.time.LocalDateTime;

import com.restaurant.reservation_api.enums.ReservationStatus;

public class ReservationResponse {
    private Long id;

    private Long restaurantId;

    private String restaurantName;

    private String customerName;
    private String customerEmail;

    private ReservationStatus status;

    private LocalDateTime reservationTime;

    private Integer guestCount;

    private String tableName;

    private Integer tableCapacity;

    public ReservationResponse() {

    }

    public ReservationResponse(Long id, Long restaurantId, String restaurantName,
            String customerName, String customerEmail, ReservationStatus status,
            LocalDateTime reservationTime, Integer guestCount, String tableName, Integer tableCapacity) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.status = status;
        this.reservationTime = reservationTime;
        this.guestCount = guestCount;
        this.tableName = tableName;
        this.tableCapacity = tableCapacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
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

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public Integer getTableCapacity() {
        return tableCapacity;
    }

    public void setTableCapacity(Integer tableCapacity) {
        this.tableCapacity = tableCapacity;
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

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

}
