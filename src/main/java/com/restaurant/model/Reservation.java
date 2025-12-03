package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Future(message = "Reservation date must be in the future")
    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;
    
    @NotNull
    @Column(name = "reservation_time", nullable = false)
    private LocalTime reservationTime;
    
    // Changed from Integer to int to avoid null issues
    @Min(value = 1, message = "Party size must be at least 1")
    @Column(name = "party_size", nullable = false)
    private int partySize;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;
    
    public Reservation() {
        // JPA requirement
    }
    
    public Reservation(LocalDate reservationDate, LocalTime reservationTime, 
                      int partySize, Customer customer, RestaurantTable table) {
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.partySize = partySize;
        this.customer = customer;
        this.table = table;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDate getReservationDate() {
        return reservationDate;
    }
    
    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }
    
    public LocalTime getReservationTime() {
        return reservationTime;
    }
    
    public void setReservationTime(LocalTime reservationTime) {
        this.reservationTime = reservationTime;
    }
    
    public int getPartySize() {
        return partySize;
    }
    
    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }
    
    public ReservationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public RestaurantTable getTable() {
        return table;
    }
    
    public void setTable(RestaurantTable table) {
        this.table = table;
    }
    
    public boolean canBeCancelled() {
        return status == ReservationStatus.PENDING || status == ReservationStatus.CONFIRMED;
    }
    
    public boolean isCompleted() {
        return status == ReservationStatus.COMPLETED;
    }
    
    @Override
    public String toString() {
        return String.format("Reservation{id=%d, date=%s, time=%s, party=%d}", 
                           id, reservationDate, reservationTime, partySize);
    }
}
