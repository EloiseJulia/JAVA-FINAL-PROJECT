package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.restaurant.reservation_api.constants.ReservationConstants;

@Entity
@Table(name = "reservations")
public class Reservation {

    public enum Status {
        PENDING("Pending"),
        CONFIRMED("Confirmed"),
        CANCELLED("Cancelled"),
        COMPLETED("Completed"),
        NO_SHOW("No Show");

        private final String displayName;

        Status(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isCancellable() {
            return this == PENDING || this == CONFIRMED;
        }

        public boolean isActive() {
            return this == PENDING || this == CONFIRMED;
        }

        public boolean canTransitionTo(Status targetStatus) {
            switch (this) {
                case PENDING:
                    return targetStatus == CONFIRMED || targetStatus == CANCELLED;
                case CONFIRMED:
                    return targetStatus == COMPLETED || targetStatus == CANCELLED || targetStatus == NO_SHOW;
                case CANCELLED:
                    return false;
                case COMPLETED:
                    return false;
                case NO_SHOW:
                    return false;
                default:
                    return false;
            }
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reservationNumber;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    @Column(nullable = false)
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    @Column(nullable = false)
    private LocalDateTime endTime;

    @Min(value = 1, message = "Number of guests must be at least 1")
    @Column(nullable = false)
    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    private String specialRequests;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToMany
    @JoinTable(name = "reservation_tables", joinColumns = @JoinColumn(name = "reservation_id"), inverseJoinColumns = @JoinColumn(name = "table_id"))
    private List<RestaurantTable> tables = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Reservation() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Reservation(String reservationNumber, LocalDateTime startTime, LocalDateTime endTime,
            Integer numberOfGuests, Customer customer, Restaurant restaurant) {
        this();
        this.reservationNumber = reservationNumber;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.restaurant = restaurant;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReservationNumber() {
        return reservationNumber;
    }

    public void setReservationNumber(String reservationNumber) {
        this.reservationNumber = reservationNumber;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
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

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public List<RestaurantTable> getTables() {
        return tables;
    }

    public void setTables(List<RestaurantTable> tables) {
        this.tables = tables;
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

    // Business methods
    public void addTable(RestaurantTable table) {
        if (!tables.contains(table)) {
            tables.add(table);
            table.getReservations().add(this);
        }
    }

    public void removeTable(RestaurantTable table) {
        if (tables.contains(table)) {
            tables.remove(table);
            table.getReservations().remove(this);
        }
    }

    public int getTotalCapacity() {
        return tables.stream()
                .mapToInt(RestaurantTable::getCapacity)
                .sum();
    }

    public boolean isCapacitySufficient() {
        return getTotalCapacity() >= numberOfGuests;
    }

    public boolean isActive() {
        return status.isActive();
    }

    public boolean canBeCancelled() {
        return status.isCancellable();
    }

    // try to change status, return true if successful
    public boolean tryChangeStatus(Status newStatus) {
        if (status.canTransitionTo(newStatus)) {
            this.status = newStatus;
            return true;
        }
        return false;
    }

    public boolean confirm() {
        return tryChangeStatus(Status.CONFIRMED);
    }

    public boolean cancel() {
        return tryChangeStatus(Status.CANCELLED);
    }

    public boolean markAsCompleted() {
        return tryChangeStatus(Status.COMPLETED);
    }

    public boolean markAsNoShow() {
        return tryChangeStatus(Status.NO_SHOW);
    }

    // check if this reservation conflicts with another reservation
    public boolean conflictsWith(Reservation other) {
        if (!this.restaurant.getId().equals(other.getRestaurant().getId())) {
            return false; // different restaurants, no conflict
        }

        // check time overlap
        boolean timeOverlap = (this.startTime.isBefore(other.getEndTime()) &&
                this.endTime.isAfter(other.getStartTime()));

        if (!timeOverlap) {
            return false; // no time overlap, no conflict
        }

        // check for common tables
        for (RestaurantTable table : this.tables) {
            if (other.getTables().contains(table)) {
                return true; // time overlap and common table found, conflict exists
            }
        }

        return false; // otherwise, no conflict
    }

    // Pre-persist and pre-update callbacks
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();

        // Generate reservation number if not set
        if (reservationNumber == null || reservationNumber.isEmpty()) {
            reservationNumber = generateReservationNumber();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    private String generateReservationNumber() {
        // format: RES-YYYYMMDD-HHMMSS-RANDOM
        LocalDateTime now = LocalDateTime.now();
        String dateTime = String.format("%04d%02d%02d-%02d%02d%02d",
                now.getYear(), now.getMonthValue(), now.getDayOfMonth(),
                now.getHour(), now.getMinute(), now.getSecond());
        int random = (int) (Math.random() * 1000);
        return ReservationConstants.RESERVATION_PREFIX + "-" + dateTime + "-" + random;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", reservationNumber='" + reservationNumber + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", numberOfGuests=" + numberOfGuests +
                ", status=" + status +
                '}';
    }
}