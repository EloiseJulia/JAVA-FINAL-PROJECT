package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@jakarta.persistence.Table(name = "tables", uniqueConstraints = @UniqueConstraint(columnNames = { "restaurant_id",
        "table_number" }))
public class Table {
    private static final int MIN_CAPACITY = 1;
    private static final int MAX_CAPACITY = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Table number is required")
    @Column(name = "table_number", nullable = false)
    private Integer tableNumber;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be positive")
    @Min(value = MIN_CAPACITY, message = "Capacity must be at least " + MIN_CAPACITY)
    @Column(nullable = false)
    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    public Table() {
    }

    public Table(Integer tableNumber, Integer capacity, Restaurant restaurant) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurant = restaurant;
    }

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
        if (tableNumber == null || tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be positive");
        }
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        if (capacity == null || capacity < MIN_CAPACITY) {
            throw new IllegalArgumentException("Capacity must be at least " + MIN_CAPACITY);
        }
        if (capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Capacity cannot exceed " + MAX_CAPACITY);
        }
        this.capacity = capacity;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
}
