package com.restaurant.reservationapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    public static final int RESERVATION_DURATION_HOURS = 2;
    public static final int MIN_GUESTS = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Future(message = "Reservation time must be in the future")
    @NotNull(message = "Reservation time cannot be null")
    @Column(nullable = false)
    private LocalDateTime reservationTime;

    @NotNull(message = "End time cannot be null")
    @Column(nullable = false)
    private LocalDateTime endTime;

    @Min(value = MIN_GUESTS, message = "Number of guests must be at least " + MIN_GUESTS)
    @Column(nullable = false)
    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable table;

    public Reservation() {}

    public Reservation(LocalDateTime reservationTime, Integer numberOfGuests,
                       Customer customer, DiningTable table) {
        this.reservationTime = reservationTime;
        this.endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.table = table;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
        this.endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
    }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { this.numberOfGuests = numberOfGuests; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public DiningTable getTable() { return table; }
    public void setTable(DiningTable table) { this.table = table; }
}
