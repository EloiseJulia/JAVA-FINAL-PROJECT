package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "diningTables")
public class DiningTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "restaurant_id", referencedColumnName = "id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    @NotNull(message = "Capacity is required")
    @Min(value = 0, message = "Capacity must be positive")
    @Max(value = 20, message = "WOW what a big table!")
    private Integer capacity;

    @Column(nullable = false)
    @NotNull(message = "Table number is required")
    @Min(value = 0, message = "Table number must be positive")
    private Integer table_number;

    public DiningTable() {

    }

    public DiningTable(Integer capacity, Integer table_number, Restaurant restaurant) {
        this.capacity = capacity;
        this.table_number = table_number;
        this.restaurant = restaurant;
        restaurant.getTables().add(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getTable_number() {
        return table_number;
    }

    public void setTable_number(Integer table_number) {
        this.table_number = table_number;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private String status;
}
