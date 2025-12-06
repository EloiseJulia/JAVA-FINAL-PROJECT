package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

import static com.restaurant.reservation_api.util.ValidationConstants.*;

@Data
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Reservation date is required")
    @Column(nullable = false)
    private LocalDate reservationDate; 

    @NotNull(message = "Reservation time is required")
    @Column(nullable = false)
    private LocalTime reservationTime; 

    @NotNull(message = "Guest count is required")
    @Min(value = MIN_GUEST_COUNT, message = "Guest count must be at least " + MIN_GUEST_COUNT)
    @Column(nullable = false)
    private Integer guestCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @NotNull(message = "Customer is required")
    @ManyToOne 
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull(message = "Table is required")
    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table; 
}