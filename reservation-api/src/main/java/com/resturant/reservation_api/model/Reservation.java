package com.resturant.reservation_api.model;

import com.resturant.reservation_api.model.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;


@Entity
@jakarta.persistence.Table(name = "reservation")
public class Reservation {
    
    // Reservation duration constant (hours)
    public static final int RESERVATION_DURATION_HOURS = 2;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Reservation time cannot be empty")
    @Future(message = "Reservation time must be in the future")
    @Column(name = "reservation_time", nullable = false)
    private LocalDateTime reservationTime;
    
    @NotNull(message = "Party size cannot be empty")
    @Min(value = 1, message = "Party size must be greater than 0")
    @Column(name = "party_size", nullable = false)
    private int partySize;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @Column(name = "special_requests", length = 500)
    private String specialRequests;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Many-to-one relationship: multiple reservations belong to one customer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    // Many-to-one relationship: multiple reservations belong to one restaurant
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    // Many-to-one relationship: multiple reservations can be for the same table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private Table table;
    
    // Default constructor
    public Reservation() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Constructor with parameters
    public Reservation(LocalDateTime reservationTime, int partySize, Customer customer, Restaurant restaurant, Table table) {
        this();
        this.reservationTime = reservationTime;
        this.partySize = partySize;
        this.customer = customer;
        this.restaurant = restaurant;
        this.table = table;
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Confirm reservation
     */
    public void confirm() {
        if (this.status == ReservationStatus.PENDING) {
            this.status = ReservationStatus.CONFIRMED;
            updateTimestamp();
        }
    }
    
    /**
     * Cancel reservation
     */
    public void cancel() {
        if (this.status.isCancellable()) {
            this.status = ReservationStatus.CANCELLED;
            updateTimestamp();
        }
    }
    
    /**
     * Complete reservation
     */
    public void complete() {
        if (this.status == ReservationStatus.CONFIRMED) {
            this.status = ReservationStatus.COMPLETED;
            updateTimestamp();
        }
    }
    
    /**
     * Mark reservation as no-show
     */
    public void markAsNoShow() {
        if (this.status == ReservationStatus.CONFIRMED) {
            this.status = ReservationStatus.NO_SHOW;
            updateTimestamp();
        }
    }
    
    /**
     * Update timestamp
     */
    private void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Get reservation end time
     */
    public LocalDateTime getEndTime() {
        return reservationTime.plusHours(RESERVATION_DURATION_HOURS);
    }
    
    /**
     * Check if reservation is within specified time range
     */
    public boolean isWithinTimeRange(LocalDateTime start, LocalDateTime end) {
        return !reservationTime.isBefore(start) && !reservationTime.isAfter(end);
    }
    
    /**
     * Check if reservation conflicts with another reservation
     */
    public boolean conflictsWith(Reservation other) {
        LocalDateTime thisEnd = this.getEndTime();
        LocalDateTime otherEnd = other.getEndTime();
        return this.reservationTime.isBefore(otherEnd) && thisEnd.isAfter(other.getReservationTime());
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDateTime getReservationTime() {
        return reservationTime;
    }
    
    public void setReservationTime(LocalDateTime reservationTime) {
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
        updateTimestamp();
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public Restaurant getRestaurant() {
        return restaurant;
    }
    
    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
    
    public Table getTable() {
        return table;
    }
    
    public void setTable(Table table) {
        this.table = table;
    }
    
    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", reservationTime=" + reservationTime +
                ", partySize=" + partySize +
                ", status=" + status +
                ", restaurantId=" + (restaurant != null ? restaurant.getId() : null) +
                ", tableNumber=" + (table != null ? table.getTableNumber() : null) +
                ", customerId=" + (customer != null ? customer.getId() : null) +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Reservation that = (Reservation) o;
        
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}