package com.restaurant.dto.response;

import com.restaurant.model.ReservationStatus;

import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private LocalDateTime reservationTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private Long customerId;
    private String customerName;
    private Long tableId;
    private Integer tableNumber;
    private Long restaurantId;
    private String restaurantName;

    public ReservationResponse() {
    }

    public ReservationResponse(Long id, LocalDateTime reservationTime, Integer numberOfGuests,
                              ReservationStatus status, Long customerId, String customerName,
                              Long tableId, Integer tableNumber, Long restaurantId, String restaurantName) {
        this.id = id;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customerId = customerId;
        this.customerName = customerName;
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Long getTableId() {
        return tableId;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }
}

