// src/main/java/com/restaurant/entity/Reservation.java
package com.restaurant.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "table_id")
    private Table table;

    private LocalDateTime reservationTime;
    private int durationMinutes;
    private String status; // e.g., "PENDING", "CONFIRMED", "CANCELLED"
}