package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    public enum ReservationStatus {
        PENDING,
        CONFIRMED,
        COMPLETED,
        CANCELLED
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Reservation date and time is required")
    @Column(name = "reservation_time", nullable = false)
    private LocalDateTime reservationTime;
    
    @NotNull(message = "Duration is required")
    @Min(value = 30, message = "Duration must be at least 30 minutes")
    @Column(nullable = false)
    private Integer duration; // in minutes
    
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    @Column(name = "number_of_guests", nullable = false)
    private Integer numberOfGuests;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;
    
    @Column(name = "special_requests")
    private String specialRequests;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // Constructors
    public Reservation() {}
    
    public Reservation(LocalDateTime reservationTime, Integer duration, Integer numberOfGuests, 
                      Customer customer, RestaurantTable table) {
        this.reservationTime = reservationTime;
        this.duration = duration;
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.table = table;
        this.status = ReservationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) { 
        this.reservationTime = reservationTime;
        this.updatedAt = LocalDateTime.now();
    }
    
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { 
        this.duration = duration;
        this.updatedAt = LocalDateTime.now();
    }
    
    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { 
        this.numberOfGuests = numberOfGuests;
        this.updatedAt = LocalDateTime.now();
    }
    
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { 
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { 
        this.customer = customer;
        this.updatedAt = LocalDateTime.now();
    }
    
    public RestaurantTable getTable() { return table; }
    public void setTable(RestaurantTable table) { 
        this.table = table;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { 
        this.specialRequests = specialRequests;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // Business logic methods
    public LocalDateTime getEndTime() {
        return reservationTime.plusMinutes(duration);
    }
    
    public boolean isOverlapping(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime thisEndTime = getEndTime();
        return reservationTime.isBefore(endTime) && thisEndTime.isAfter(startTime);
    }
    
    public boolean canBeConfirmed() {
        return status == ReservationStatus.PENDING;
    }
    
    public boolean canBeCancelled() {
        return status == ReservationStatus.PENDING || status == ReservationStatus.CONFIRMED;
    }
    
    public boolean isActive() {
        return status == ReservationStatus.PENDING || status == ReservationStatus.CONFIRMED;
    }
    
    public void confirm() {
        if (canBeConfirmed()) {
            status = ReservationStatus.CONFIRMED;
            updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Reservation cannot be confirmed in current status: " + status);
        }
    }
    
    public void cancel() {
        if (canBeCancelled()) {
            status = ReservationStatus.CANCELLED;
            updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Reservation cannot be cancelled in current status: " + status);
        }
    }
    
    public void complete() {
        if (status == ReservationStatus.CONFIRMED) {
            status = ReservationStatus.COMPLETED;
            updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Only confirmed reservations can be completed");
        }
    }
    
    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", reservationTime=" + reservationTime +
                ", duration=" + duration +
                ", numberOfGuests=" + numberOfGuests +
                ", status=" + status +
                ", customer=" + (customer != null ? customer.getFullName() : "null") +
                ", table=" + (table != null ? "Table " + table.getTableNumber() : "null") +
                '}';
    }
}