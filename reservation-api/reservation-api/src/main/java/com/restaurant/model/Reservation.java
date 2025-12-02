package com.restaurant.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservation")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer numberOfGuests;
    private ReservationStatus status;

    @OneToMany
    private Customer customer;
    @OneToMany
    private RestaurantTable restaurantTable;

    private LocalDateTime createdAt;

    public Reservation() {

    }

    public Reservation(Long id, LocalDate reservationDate, LocalTime startTime,
            LocalTime endTime, Integer numberOfGuests, ReservationStatus status) {
        this.id = id;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
    }
}
