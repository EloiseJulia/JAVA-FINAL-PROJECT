package com.restaurant.reservation_api.model;

import com.restaurant.reservation_api.model.enums.ReservationStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;


@Entity
@Table(name = "reservations")
public class Reservation {
    
    private static final int RESERVATION_DURATION_HOURS = 2;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDate date;
    
    @Column(nullable = false)
    private LocalTime time;
    
    @Column(name = "number_of_guests", nullable = false)
    private Integer numberOfGuests;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    public Reservation() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Reservation(LocalDate date, LocalTime time, Integer numberOfGuests,
                      Customer customer, RestaurantTable table, Restaurant restaurant) {
        this.date = date;
        this.time = time;
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.table = table;
        this.restaurant = restaurant;
        this.createdAt = LocalDateTime.now();
    }
    
    public LocalDateTime getDateTime() {
        return LocalDateTime.of(date, time);
    }
    
    public LocalDateTime getEndDateTime() {
        return getDateTime().plusHours(RESERVATION_DURATION_HOURS);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void cancel() {
        if (this.status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation is already cancelled");
        }
        if (this.status == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed reservation");
        }
        this.status = ReservationStatus.CANCELLED;
    }
    
    public void confirm() {
        if (this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException("Only pending reservations can be confirmed");
        }
        this.status = ReservationStatus.CONFIRMED;
    }
    
    public void complete() {
        if (this.status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed reservations can be completed");
        }
        this.status = ReservationStatus.COMPLETED;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean conflictsWith(Reservation other) {
        if (!this.table.getId().equals(other.getTable().getId())) {
            return false;
        }
        if (!this.date.equals(other.getDate())) {
            return false;
        }
        
        LocalDateTime thisStart = this.getDateTime();
        LocalDateTime thisEnd = this.getEndDateTime();
        LocalDateTime otherStart = other.getDateTime();
        LocalDateTime otherEnd = other.getEndDateTime();
        
        return thisStart.isBefore(otherEnd) && otherStart.isBefore(thisEnd);
    }
    
    public boolean isInPast() {
        return getDateTime().isBefore(LocalDateTime.now());
    }
    
    public boolean isDuringRestaurantHours() {
        return restaurant.isOpenAt(time);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    
    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { 
        this.numberOfGuests = numberOfGuests; 
    }
    
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    
    public RestaurantTable getTable() { return table; }
    public void setTable(RestaurantTable table) { this.table = table; }
    
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
}