package com.restaurant.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import com.restaurant.model.enums.ReservationStatus;

@Entity
@Table(name = "restaurant_tables",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"restaurant_id", "table_number"}))
public class RestaurantTable {

    public static final int MAX_TABLE_CAPACITY = 20;
    public static final int MAX_LOCATION_LENGTH = 50;
    public static final int RESERVATION_DURATION_HOURS = 2;
    
    public static final String ERROR_TABLE_NUMBER_REQUIRED = "Table number is required";
    public static final String ERROR_CAPACITY_REQUIRED = "Table capacity is required";
    public static final String ERROR_CAPACITY_MIN_VALUE = "Capacity must be at least 1";
    public static final String ERROR_CAPACITY_MAX_VALUE = "Capacity cannot exceed " + MAX_TABLE_CAPACITY;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = ERROR_TABLE_NUMBER_REQUIRED)
    @Column(name = "table_number", nullable = false)
    private Integer tableNumber;
    
    @NotNull(message = ERROR_CAPACITY_REQUIRED)
    @Min(value = 1, message = ERROR_CAPACITY_MIN_VALUE)
    @Max(value = MAX_TABLE_CAPACITY, message = ERROR_CAPACITY_MAX_VALUE)
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(length = MAX_LOCATION_LENGTH)
    private String location; // e.g., "Window", "Patio", "Private Room"
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @OneToMany(mappedBy = "table", cascade = CascadeType.REMOVE)
    private List<Reservation> reservations = new ArrayList<>();
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    // Constructors
    public RestaurantTable() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    public RestaurantTable(Integer tableNumber, Integer capacity, String location) {
        this();
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.location = location;
    }
    
    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    // Helper methods
    public boolean isAvailableAt(java.time.LocalDate date, java.time.LocalTime time) {
        if (reservations.isEmpty()) {
            return true;
        }
        
        // Check if any active reservation conflicts with requested time
        return reservations.stream()
            .filter(r -> r.getReservationDate().equals(date))
            .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
            .noneMatch(r -> isTimeConflict(r.getReservationTime(), time));
    }
    
    private boolean isTimeConflict(java.time.LocalTime existingTime, 
                                 java.time.LocalTime requestedTime) {
        java.time.LocalTime existingEnd = existingTime.plusHours(RESERVATION_DURATION_HOURS);
        java.time.LocalTime requestedEnd = requestedTime.plusHours(RESERVATION_DURATION_HOURS);
        
        return requestedTime.isBefore(existingEnd) && requestedEnd.isAfter(existingTime);
    }
    
    public Integer getReservationCount() {
        return reservations.size();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public Restaurant getRestaurant() {
        return restaurant;
    }
    
    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
    
    public List<Reservation> getReservations() {
        return reservations;
    }
    
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
    
    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "RestaurantTable{" +
                "id=" + id +
                ", tableNumber=" + tableNumber +
                ", capacity=" + capacity +
                ", location='" + location + '\'' +
                ", restaurant=" + (restaurant != null ? restaurant.getName() : "null") +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        RestaurantTable that = (RestaurantTable) o;
        
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (tableNumber != null ? !tableNumber.equals(that.tableNumber) : that.tableNumber != null) return false;
        return restaurant != null ? restaurant.equals(that.restaurant) : that.restaurant == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (tableNumber != null ? tableNumber.hashCode() : 0);
        result = 31 * result + (restaurant != null ? restaurant.hashCode() : 0);
        return result;
    }
}