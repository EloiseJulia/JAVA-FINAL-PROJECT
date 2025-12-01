package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "reservations")
public class Reservation {
    private static final int MIN_GUESTS = 1;
    private static final int MAX_GUESTS = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull(message = "Table is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private Table table;

    @NotNull(message = "Reservation date and time is required")
    @Column(nullable = false)
    private LocalDateTime reservationDateTime;

    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    @Min(value = MIN_GUESTS, message = "Number of guests must be at least " + MIN_GUESTS)
    @Column(nullable = false)
    private Integer numberOfGuests;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    public Reservation() {
    }

    public Reservation(Customer customer, Table table, LocalDateTime reservationDateTime, Integer numberOfGuests) {
        this.customer = customer;
        this.table = table;
        this.reservationDateTime = reservationDateTime;
        this.numberOfGuests = numberOfGuests;
        this.status = ReservationStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        this.customer = customer;
    }

    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        if (table == null) {
            throw new IllegalArgumentException("Table cannot be null");
        }
        this.table = table;
    }

    public LocalDateTime getReservationDateTime() {
        return reservationDateTime;
    }

    public void setReservationDateTime(LocalDateTime reservationDateTime) {
        if (reservationDateTime == null) {
            throw new IllegalArgumentException("Reservation date and time cannot be null");
        }
        this.reservationDateTime = reservationDateTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        if (numberOfGuests == null || numberOfGuests < MIN_GUESTS) {
            throw new IllegalArgumentException("Number of guests must be at least " + MIN_GUESTS);
        }
        if (numberOfGuests > MAX_GUESTS) {
            throw new IllegalArgumentException("Number of guests cannot exceed " + MAX_GUESTS);
        }
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }
}
