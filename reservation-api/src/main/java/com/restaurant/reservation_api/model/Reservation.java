// src/main/java/com/restaurant/reservation_api/model/Reservation.java
package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @FutureOrPresent
    private LocalDateTime reservationTime;

    @Min(1)
    private int guests;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    private Table table;

    // getter & setter
    public Long getId() { return id; }
    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime t) { this.reservationTime = t; }
    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Table getTable() { return table; }
    public void setTable(Table table) { this.table = table; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private LocalDateTime reservationTime;
        private int guests;
        private Customer customer;
        private Table table;
        private ReservationStatus status = ReservationStatus.PENDING;
        public Builder reservationTime(LocalDateTime t) { this.reservationTime = t; return this; }
        public Builder guests(int g) { this.guests = g; return this; }
        public Builder customer(Customer c) { this.customer = c; return this; }
        public Builder table(Table t) { this.table = t; return this; }
        public Builder status(ReservationStatus s) { this.status = s; return this; }
        public Reservation build() {
            Reservation r = new Reservation();
            r.reservationTime = reservationTime;
            r.guests = guests;
            r.customer = customer;
            r.table = table;
            r.status = status;
            return r;
        }
    }
}