package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    public enum Status {
        PENDING, CONFIRMED, CANCELLED, COMPLETED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime reservationTime;

    @Column(nullable = false)
    private Integer guestCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private TableEntity tableEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    public Reservation() {
    }

    public Reservation(Long id, LocalDateTime reservationTime, Integer guestCount, Status status,
            Customer customer, TableEntity tableEntity, Restaurant restaurant) {
        this.id = id;
        this.reservationTime = reservationTime;
        this.guestCount = guestCount;
        this.status = status;
        this.customer = customer;
        this.tableEntity = tableEntity;
        this.restaurant = restaurant;
    }

    // Builder: Easy for creating objects with required fields
    public static ReservationBuilder builder() {
        return new ReservationBuilder();
    }

    public static class ReservationBuilder {
        private Long id;
        private LocalDateTime reservationTime;
        private Integer guestCount;
        private Status status;
        private Customer customer;
        private TableEntity tableEntity;
        private Restaurant restaurant;

        public ReservationBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ReservationBuilder reservationTime(LocalDateTime reservationTime) {
            this.reservationTime = reservationTime;
            return this;
        }

        public ReservationBuilder guestCount(Integer guestCount) {
            this.guestCount = guestCount;
            return this;
        }

        public ReservationBuilder status(Status status) {
            this.status = status;
            return this;
        }

        public ReservationBuilder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public ReservationBuilder tableEntity(TableEntity tableEntity) {
            this.tableEntity = tableEntity;
            return this;
        }

        public ReservationBuilder restaurant(Restaurant restaurant) {
            this.restaurant = restaurant;
            return this;
        }

        public Reservation build() {
            return new Reservation(id, reservationTime, guestCount, status,
                    customer, tableEntity, restaurant);
        }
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

    public Integer getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(Integer guestCount) {
        this.guestCount = guestCount;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public TableEntity getTableEntity() {
        return tableEntity;
    }

    public void setTableEntity(TableEntity tableEntity) {
        this.tableEntity = tableEntity;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
}
