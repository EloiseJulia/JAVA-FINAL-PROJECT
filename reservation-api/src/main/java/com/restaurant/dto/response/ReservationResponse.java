package com.restaurant.dto.response;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import java.time.LocalDateTime;

public class ReservationResponse {
    private final Long id;
    private final LocalDateTime reservationTime;
    private final int partySize;
    private final ReservationStatus status;
    private final String customerName;
    private final String tableName;
    private final Long restaurantId;

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.reservationTime = reservation.getReservationTime();
        this.partySize = reservation.getPartySize();
        this.status = reservation.getStatus();

        // 拼接姓名，避免前端处理
        this.customerName = reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName();
        this.tableName = reservation.getDiningTable().getTableNumber();
        this.restaurantId = reservation.getDiningTable().getRestaurant().getId();
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public int getPartySize() {
        return partySize;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getTableName() {
        return tableName;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }
}