package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")  // name = "reservations" (字符串)
public class Reservation {
    public static final int DURATION_MINUTES = 120;
    public static final int BUFFER_MINUTES = 30;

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

    @NotNull(message = "Date is required")
    @Column(name = "reservation_date")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time")
    private LocalTime startTime;

    @Min(value = 1, message = "Guests must be at least 1")
    private Integer guests;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    private ReservationStatus status = ReservationStatus.PENDING;

    // Constructors
    public Reservation() {}

    public Reservation(Customer customer, Table table, LocalDate date, LocalTime startTime, Integer guests) {
        this.customer = customer;
        this.table = table;
        this.date = date;
        this.startTime = startTime;
        this.guests = guests;
    }

    // Getters/Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Table getTable() { return table; }
    public void setTable(Table table) { this.table = table; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public Integer getGuests() { return guests; }
    public void setGuests(Integer guests) { this.guests = guests; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    // Business method for overlap check
    public boolean overlapsWith(LocalDate otherDate, LocalTime otherStart) {
        if (!date.equals(otherDate)) return false;
        LocalTime endTime = startTime.plusMinutes(DURATION_MINUTES);
        LocalTime otherEnd = otherStart.plusMinutes(DURATION_MINUTES);
        return startTime.isBefore(otherEnd) && otherStart.isBefore(endTime);
    }
}