package com.restaurant.restaurant_api.model.entity;

import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.model.enums.TableStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "restaurant_tables")
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_number", nullable = false)
    private Integer tableNumber; // 改为 tableNumber 保持统一

    @Column(name = "table_name")
    private String name; // 保留 name 作为可选别名

    @Column(nullable = false)
    private Integer capacity;

    @Column(length = 500)
    private String location;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableStatus status = TableStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public RestaurantTable() {
    }

    public RestaurantTable(Integer tableNumber, Integer capacity,
            String location, String description) {
        setTableNumber(tableNumber);
        setCapacity(capacity);
        this.location = location;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== GETTERS & SETTERS ====================

    public Long getId() {
        return id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        if (tableNumber != null && tableNumber <= 0) {
            throw new ValidationException("Table number must be positive");
        }
        this.tableNumber = tableNumber;
        this.updatedAt = LocalDateTime.now();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        if (capacity != null && (capacity < 1 || capacity > 50)) {
            throw new ValidationException("Table capacity must be between 1 and 50");
        }
        this.capacity = capacity;
        this.updatedAt = LocalDateTime.now();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
        this.updatedAt = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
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
     * Check if table is available for a specific time
     */
    public boolean isAvailable() {
        return status == TableStatus.AVAILABLE;
    }

    /**
     * Check if table can accommodate given number of guests
     */
    public boolean canAccommodate(int numberOfGuests) {
        return capacity != null && numberOfGuests <= capacity;
    }

    /**
     * Get display name (prefers name, falls back to table number)
     */
    public String getDisplayName() {
        if (name != null && !name.trim().isEmpty()) {
            return name;
        }
        return "Table " + tableNumber;
    }

    /**
     * Check if table is occupied (reserved or in use)
     */
    public boolean isOccupied() {
        return status == TableStatus.OCCUPIED || status == TableStatus.RESERVED;
    }

    /**
     * Check if table needs maintenance
     */
    public boolean needsMaintenance() {
        return status == TableStatus.MAINTENANCE;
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
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== TO STRING ====================

    @Override
    public String toString() {
        return "RestaurantTable{" +
                "id=" + id +
                ", tableNumber=" + tableNumber +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", location='" + location + '\'' +
                ", status=" + status +
                ", restaurantId=" + (restaurant != null ? restaurant.getId() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}