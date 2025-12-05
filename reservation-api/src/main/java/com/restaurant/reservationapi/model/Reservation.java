package com.restaurant.reservationapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import static com.restaurant.reservationapi.config.AppConstraints.RESERVATION_DURATION_HOURS;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime reservationTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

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
