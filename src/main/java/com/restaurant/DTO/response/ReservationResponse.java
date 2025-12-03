package com.restaurant.DTO.response;

import java.time.LocalDateTime;

import com.restaurant.entity.enums.ReservationStatus;

public class ReservationResponse {
    private Long id;
    private LocalDateTime reservationTime;;
    private int numberOfGuests;
    private ReservationStatus status;
    private CustomerResponse customer;
    private TableSummary table;
    private RestaurantSummary restaurant;

    public ReservationResponse(Long id, LocalDateTime reservationTime, int numberOfGuests, ReservationStatus status,
            CustomerResponse customer, TableSummary table, RestaurantSummary restaurant) {
        this.id = id;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customer = customer;
        this.table = table;
        this.restaurant = restaurant;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public CustomerResponse getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerResponse customer) {
        this.customer = customer;
    }

    public TableSummary getTable() {
        return table;
    }

    public void setTable(TableSummary table) {
        this.table = table;
    }

    public RestaurantSummary getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(RestaurantSummary restaurant) {
        this.restaurant = restaurant;
    }
}
