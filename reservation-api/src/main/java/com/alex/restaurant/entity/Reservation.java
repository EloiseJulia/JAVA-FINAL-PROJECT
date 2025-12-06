package com.alex.restaurant.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;  // FIXED: Import for @Builder
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Data
@Builder  // FIXED: Generates .builder() method
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    private Customer customer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    private Table table;

    @NotNull
    private LocalDate date;

    @NotNull
    private LocalTime startTime;
    @Builder.Default
    private int durationMinutes = 120; // Default

    @Min(1)
    private int guests;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.PENDING;
}