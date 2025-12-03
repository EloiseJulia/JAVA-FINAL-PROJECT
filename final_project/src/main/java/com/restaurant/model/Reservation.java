package com.restaurant.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "reservations")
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
    private RestaurantTable table;  // 更新：RestaurantTable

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

    public Reservation(Customer customer, RestaurantTable table, LocalDate date, LocalTime startTime, Integer guests) {  // 更新：RestaurantTable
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
    public RestaurantTable getTable() { return table; }  // 更新：RestaurantTable
    public void setTable(RestaurantTable table) { this.table = table; }  // 更新：RestaurantTable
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