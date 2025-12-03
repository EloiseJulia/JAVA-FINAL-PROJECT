package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.model.ReservationStatus;

import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private ReservationStatus status;
    private int partySize;
    private LocalDateTime reservationStart;
    private LocalDateTime reservationEnd;
    private String notes;
    private CustomerResponse customer;
    private DiningTableResponse table;
    private RestaurantSummaryResponse restaurant;

    public ReservationResponse() {
    }

    public ReservationResponse(Long id, ReservationStatus status, int partySize, LocalDateTime reservationStart,
            LocalDateTime reservationEnd, String notes, CustomerResponse customer,
            DiningTableResponse table, RestaurantSummaryResponse restaurant) {
        this.id = id;
        this.status = status;
        this.partySize = partySize;
        this.reservationStart = reservationStart;
        this.reservationEnd = reservationEnd;
        this.notes = notes;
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

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public int getPartySize() {
        return partySize;
    }

    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }

    public LocalDateTime getReservationStart() {
        return reservationStart;
    }

    public void setReservationStart(LocalDateTime reservationStart) {
        this.reservationStart = reservationStart;
    }

    public LocalDateTime getReservationEnd() {
        return reservationEnd;
    }

    public void setReservationEnd(LocalDateTime reservationEnd) {
        this.reservationEnd = reservationEnd;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public CustomerResponse getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerResponse customer) {
        this.customer = customer;
    }

    public DiningTableResponse getTable() {
        return table;
    }

    public void setTable(DiningTableResponse table) {
        this.table = table;
    }

    public RestaurantSummaryResponse getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(RestaurantSummaryResponse restaurant) {
        this.restaurant = restaurant;
    }
}
