package com.restaurant.restaurant_api.model.entity;

import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import com.restaurant.restaurant_api.model.enums.ReservationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_date", nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(name = "number_of_guests", nullable = false)
    private Integer numberOfGuests; // 改为 numberOfGuests 保持统一

    @Column(name = "special_requests", length = 1000)
    private String specialRequests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Reservation() {
    }

    public Reservation(LocalDateTime startTime, LocalDateTime endTime,
            Integer numberOfGuests, String specialRequests) {
        setStartTime(startTime);
        setEndTime(endTime);
        setNumberOfGuests(numberOfGuests);
        this.specialRequests = specialRequests;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() {
        return id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        if (startTime != null && startTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException(ErrorMessages.PAST_RESERVATION);
        }
        this.startTime = startTime;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        if (endTime != null && startTime != null && endTime.isBefore(startTime)) {
            throw new ValidationException("End time must be after start time");
        }
        this.endTime = endTime;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        if (numberOfGuests != null && (numberOfGuests < 1 || numberOfGuests > 50)) {
            throw new ValidationException(ErrorMessages.GUESTS_COUNT_RANGE);
        }
        this.numberOfGuests = numberOfGuests;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getPartySize() {
        return numberOfGuests;
    }

    public void setPartySize(Integer partySize) {
        setNumberOfGuests(partySize);
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
        this.updatedAt = LocalDateTime.now();
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        this.updatedAt = LocalDateTime.now();
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
        this.updatedAt = LocalDateTime.now();
    }

    public RestaurantTable getTable() {
        return table;
    }

    public void setTable(RestaurantTable table) {
        this.table = table;
        this.updatedAt = LocalDateTime.now();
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

    // ==================== BUSINESS METHODS ====================

    /**
     * Check if reservation is in the past
     */
    public boolean isPastReservation() {
        return endTime != null && endTime.isBefore(LocalDateTime.now());
    }

    /**
     * Check if reservation is currently active
     */
    public boolean isCurrentlyActive() {
        LocalDateTime now = LocalDateTime.now();
        return startTime != null && endTime != null &&
                !startTime.isAfter(now) && !endTime.isBefore(now);
    }

    /**
     * Check if reservation can be cancelled
     */
    public boolean canBeCancelled() {
        return status == ReservationStatus.PENDING ||
                status == ReservationStatus.CONFIRMED;
    }

    /**
     * Check if reservation can be confirmed
     */
    public boolean canBeConfirmed() {
        return status == ReservationStatus.PENDING;
    }

    /**
     * Check if reservation overlaps with another time range
     */
    public boolean overlapsWith(LocalDateTime otherStart, LocalDateTime otherEnd) {
        if (startTime == null || endTime == null ||
                otherStart == null || otherEnd == null) {
            return false;
        }
        return !endTime.isBefore(otherStart) && !startTime.isAfter(otherEnd);
    }

    /**
     * Get reservation duration in hours
     */
    public double getDurationInHours() {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return java.time.Duration.between(startTime, endTime).toHours();
    }

    // ==================== LIFECYCLE METHODS ====================

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
        if (this.startTime != null && this.endTime == null) {
            this.endTime = this.startTime.plusHours(2);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== TO STRING ====================

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", numberOfGuests=" + numberOfGuests +
                ", status=" + status +
                ", customerId=" + (customer != null ? customer.getId() : null) +
                ", restaurantId=" + (restaurant != null ? restaurant.getId() : null) +
                ", tableId=" + (table != null ? table.getId() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}