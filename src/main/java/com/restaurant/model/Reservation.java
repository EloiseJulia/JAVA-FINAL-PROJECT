package com.restaurant.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate reservationDate;
    private LocalTime reservationTime;
    private int numberOfGuests;
    private String status = "PENDING"; // PENDING, CONFIRMED, CANCELLED, COMPLETED

    @ManyToOne
    private Customer customer;

    @ManyToOne
    private RestaurantTable table;
}