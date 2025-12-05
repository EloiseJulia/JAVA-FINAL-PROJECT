package com.example.restaurant_reservation_system.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "reservations")
public class Reservation {
    public enum Status {
        PENDING,      // to be confirmed
        CONFIRMED,    // confirmed
        CANCELLED,    // cancelled
        COMPLETED     // completed
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private Table table;

    @NotNull
    private LocalDateTime reservationTime; // reservation start time

    @Min(1)
    private int numberOfGuests;

    @Enumerated(EnumType.STRING)
    @NotNull
    private Status status = Status.PENDING;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime reservationEndTime;

    // Constructors
    public Reservation() {}

    public Reservation(Customer customer, Table table, LocalDateTime reservationTime, int numberOfGuests, LocalDateTime reservationEndTime) {
        this.customer = customer;
        this.table = table;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.reservationEndTime = reservationEndTime;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Table getTable() {
        return table;
    }
    public void setTable(Table table) {
        this.table = table;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }
    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }

    public LocalDateTime getReservationEndTime() {
        return  reservationEndTime;
    }

    public void setReservationEndTime(LocalDateTime reservationTime) {
        this.reservationEndTime = reservationTime;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }
    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public Status getStatus() {
        return status;
    }
    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation that = (Reservation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Reservation{id=" + id +
                ", reservationTime=" + reservationTime +
                ", guests=" + numberOfGuests +
                ", status=" + status +
                '}';
    }
}
