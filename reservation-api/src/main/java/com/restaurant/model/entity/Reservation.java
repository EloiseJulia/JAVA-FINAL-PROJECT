package com.restaurant.model.entity;

import com.restaurant.model.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    public static final int MAX_GUESTS = 20;
    public static final int STATUS_FIELD_LENGTH = 20;
    public static final int SPECIAL_REQUESTS_MAX_LENGTH = 500;
    public static final int CANCELLATION_REASON_MAX_LENGTH = 200;
    public static final int RESERVATION_DURATION_HOURS = 2;
    public static final int CANCELLATION_DEADLINE_HOURS = 1;

    public static final String ERROR_ONLY_PENDING_CAN_BE_CONFIRMED = "Only pending reservations can be confirmed";
    public static final String ERROR_RESERVATION_ALREADY_CANCELLED = "Reservation is already cancelled";
    public static final String ERROR_CANNOT_CANCEL_COMPLETED_RESERVATION = "Cannot cancel a completed reservation";
    public static final String ERROR_ONLY_CONFIRMED_CAN_BE_COMPLETED = "Only confirmed reservations can be completed";
    
    public static final String ERROR_RESERVATION_DATE_REQUIRED = "Reservation date is required";
    public static final String ERROR_RESERVATION_TIME_REQUIRED = "Reservation time is required";
    public static final String ERROR_NUMBER_OF_GUESTS_REQUIRED = "Number of guests is required";
    public static final String ERROR_AT_LEAST_ONE_GUEST_REQUIRED = "At least 1 guest is required";
    public static final String ERROR_MAX_GUESTS_EXCEEDED = "Maximum " + MAX_GUESTS + " guests allowed";
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = ERROR_RESERVATION_DATE_REQUIRED)
    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;
    
    @NotNull(message = ERROR_RESERVATION_TIME_REQUIRED)
    @Column(name = "reservation_time", nullable = false)
    private LocalTime reservationTime;
    
    @NotNull(message = ERROR_NUMBER_OF_GUESTS_REQUIRED)
    @Min(value = 1, message = ERROR_AT_LEAST_ONE_GUEST_REQUIRED)
    @Max(value = MAX_GUESTS, message = ERROR_MAX_GUESTS_EXCEEDED)
    @Column(name = "number_of_guests", nullable = false)
    private Integer numberOfGuests;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = STATUS_FIELD_LENGTH)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @Column(name = "special_requests", length = SPECIAL_REQUESTS_MAX_LENGTH)
    private String specialRequests;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
    
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "cancellation_reason", length = CANCELLATION_REASON_MAX_LENGTH)
    private String cancellationReason;
    
    // Constructors
    public Reservation() {}
    
    public Reservation(LocalDate reservationDate, LocalTime reservationTime, 
                      Integer numberOfGuests, String specialRequests) {
        this();
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.specialRequests = specialRequests;
    }
    
    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {        
            this.status = ReservationStatus.PENDING;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Business logic methods
    public boolean isUpcoming() {
        LocalDateTime reservationDateTime = LocalDateTime.of(reservationDate, reservationTime);
        return reservationDateTime.isAfter(LocalDateTime.now());
    }
    
    public boolean isPast() {
        LocalDateTime reservationDateTime = LocalDateTime.of(reservationDate, reservationTime);
        return reservationDateTime.isBefore(LocalDateTime.now());
    }
    
    public LocalDateTime getReservationDateTime() {
        return LocalDateTime.of(reservationDate, reservationTime);
    }
    
    public LocalDateTime getEndDateTime() {
        return LocalDateTime.of(reservationDate, 
                               reservationTime.plusHours(RESERVATION_DURATION_HOURS));
    }
    
    public boolean conflictsWith(LocalDate otherDate, LocalTime otherTime) {
        if (!reservationDate.equals(otherDate)) {
            return false;
        }
        
        LocalTime thisEnd = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        LocalTime otherEnd = otherTime.plusHours(RESERVATION_DURATION_HOURS);
        
        return reservationTime.isBefore(otherEnd) && thisEnd.isAfter(otherTime);
    }
    
    public void confirm() {
        if (this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException(ERROR_ONLY_PENDING_CAN_BE_CONFIRMED);
        }
        this.status = ReservationStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }
    
    public void cancel(String reason) {
        if (this.status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException(ERROR_RESERVATION_ALREADY_CANCELLED);
        }
        if (this.status == ReservationStatus.COMPLETED) {
            throw new IllegalStateException(ERROR_CANNOT_CANCEL_COMPLETED_RESERVATION);
        }
        this.status = ReservationStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
        this.cancellationReason = reason;
    }
    
    public void complete() {
        if (this.status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException(ERROR_ONLY_CONFIRMED_CAN_BE_COMPLETED);
        }
        this.status = ReservationStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }
    
    public boolean canBeCancelled() {
        if (status != ReservationStatus.PENDING && status != ReservationStatus.CONFIRMED) {
            return false;
        }
        
        LocalDateTime reservationDateTime = getReservationDateTime();
        return LocalDateTime.now()
               .plusHours(CANCELLATION_DEADLINE_HOURS)
               .isBefore(reservationDateTime);
    }
    
    // Getters and Setters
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
    
    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }
    
    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }
    
    public ReservationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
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
    
    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }
    
    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }
    
    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }
    
    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public String getCancellationReason() {
        return cancellationReason;
    }
    
    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }
    
    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", reservationDate=" + reservationDate +
                ", reservationTime=" + reservationTime +
                ", numberOfGuests=" + numberOfGuests +
                ", status=" + status +
                ", customer=" + (customer != null ? customer.getName() : "null") +
                ", table=" + (table != null ? table.getTableNumber() : "null") +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Reservation that = (Reservation) o;
        
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (reservationDate != null ? !reservationDate.equals(that.reservationDate) : that.reservationDate != null) return false;
        if (reservationTime != null ? !reservationTime.equals(that.reservationTime) : that.reservationTime != null) return false;
        return customer != null ? customer.equals(that.customer) : that.customer == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (reservationDate != null ? reservationDate.hashCode() : 0);
        result = 31 * result + (reservationTime != null ? reservationTime.hashCode() : 0);
        result = 31 * result + (customer != null ? customer.hashCode() : 0);
        return result;
    }
}