package com.example.reservation_api.model;

import java.time.LocalDateTime;

import com.example.reservation_api.model.enums.ReservationStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 使用 LocalDateTime 记录精确的预订时间
    @Future(message = "Reservation must be in the future")
    @NotNull
    private LocalDateTime reservationTime;

    @Min(value = 1, message = "Number of guests must be at least 1")
    @NotNull
    private Integer numberOfGuests;

    // 预订状态
    @Enumerated(EnumType.STRING)
    @NotNull
    private ReservationStatus status = ReservationStatus.PENDING;

    // Many-to-One with Customer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // Many-to-One with Table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private Table table;

    // Optional: Reference to the restaurant for quick query/context
    // Since Table already links to Restaurant, this might be redundant in data structure,
    // but useful for business queries. We'll rely on Table for now to keep it clean.
}