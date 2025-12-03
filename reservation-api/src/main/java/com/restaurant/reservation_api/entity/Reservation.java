package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private TableEntity table;

    @ManyToOne(optional = false)
    private Customer customer;

    private int guests;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.PENDING;

    public Reservation() {
    }

    public Reservation(TableEntity table, Customer customer, int guests, LocalDateTime startTime,
            LocalDateTime endTime) {
        this.table = table;
        this.customer = customer;
        this.guests = guests;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() {
        return id;
    }

    public TableEntity getTable() {
        return table;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getGuests() {
        return guests;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
