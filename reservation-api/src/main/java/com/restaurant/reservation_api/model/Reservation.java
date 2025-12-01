package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDateTime reservationTime;

    private int numberOfGuests;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.PENDING; // 默认状态

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "table_id")
    private RestaurantTable table;
}

enum ReservationStatus {
    PENDING, CONFIRMED, CANCELLED, COMPLETED
}