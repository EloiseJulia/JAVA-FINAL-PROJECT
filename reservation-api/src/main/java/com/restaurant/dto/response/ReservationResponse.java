package com.restaurant.dto.response;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservationResponse {

    private Long id;
    private Long tableId;
    private Integer tableNumber;
    private String restaurantName;
    private Long customerId;
    private String customerName;
    private LocalDate reservationDate;
    private LocalTime timeSlot;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private LocalDateTime createdAt;

    public ReservationResponse() {
    }

    public static ReservationResponse fromEntity(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.id = reservation.getId();
        response.tableId = reservation.getTable().getId();
        response.tableNumber = reservation.getTable().getTableNumber();
        response.restaurantName = reservation.getTable().getRestaurant().getName();
        response.customerId = reservation.getCustomer().getId();
        response.customerName = reservation.getCustomer().getName();
        response.reservationDate = reservation.getReservationDate();
        response.timeSlot = reservation.getTimeSlot();
        response.numberOfGuests = reservation.getNumberOfGuests();
        response.status = reservation.getStatus();
        response.createdAt = reservation.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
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

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalTime getTimeSlot() {
        return timeSlot;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
