package com.restaurant.reservation_api.entity;

import java.time.LocalDateTime;

import com.restaurant.reservation_api.enums.ReservationStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.ToString;

@Table(
    name = "tb_reservation",
    indexes = {@Index(name = "idx_reservation_table_time", columnList = "table_id, ")}
)
@Entity
@Getter
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long reservationId;

    @Column(name = "reservation_time")
    @NotNull(message = "The reservation time cannot be left blank")
    @Future(message = "The reservation time cannot be in the past")
    private LocalDateTime reservationTime;

    @Column(name = "people_quantity")
    @Min(value = 1, message = "The quantity of people cannot be less than 1")
    private Short peopleQuantity;

    @Column(name = "reservation_Status")
    @Enumerated(EnumType.STRING)
    private ReservationStatus reservationStatus = ReservationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "table_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_reservation_table")
    )
    @ToString.Exclude
    private DiningTable diningTable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "customer_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_reservation_customer")
    )
    @ToString.Exclude
    private Customer customer;
}
