package com.restaurant.restaurant_api.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Reservation time is required")
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;

    @Min(value = 1, message = "Number of guests must be at least 1")
    private int numberOfGuests;

    // 预订状态
    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.PENDING;

    // 一个预订属于一个 Customer
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 一个预订属于一张桌子
    @ManyToOne
    @JoinColumn(name = "table_id")
    private DiningTable table;

    public Reservation() {}

    public Long getId() { return id; }
    public LocalDateTime getReservationTime() { return reservationTime; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public ReservationStatus getStatus() { return status; }
    public Customer getCustomer() { return customer; }
    public DiningTable getTable() { return table; }

    public void setReservationTime(LocalDateTime reservationTime) { this.reservationTime = reservationTime; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setTable(DiningTable table) { this.table = table; }
}

