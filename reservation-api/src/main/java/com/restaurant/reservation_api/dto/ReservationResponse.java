package com.restaurant.reservation_api.dto;

import com.restaurant.reservation_api.entity.Reservation;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private String customerName;
    private String customerPhone;
    private LocalDateTime reservationTime;
    private Integer partySize;
    private String status;
    private Long tableId;
    private Integer tableNumber;
    private String restaurantName;
    private LocalDateTime createdAt;

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.customerName = reservation.getCustomer().getName();
        this.customerPhone = reservation.getCustomer().getPhone();
        this.reservationTime = reservation.getReservationTime();
        this.partySize = reservation.getPartySize();
        this.status = reservation.getStatus().name();
        this.tableId = reservation.getTable().getId();
        this.tableNumber = reservation.getTable().getTableNumber();
        this.restaurantName = reservation.getTable().getRestaurant().getName();
        this.createdAt = reservation.getCreatedAt();
    }

    // Getter
    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public Integer getPartySize() {
        return partySize;
    }

    public String getStatus() {
        return status;
    }

    public Long getTableId() {
        return tableId;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}