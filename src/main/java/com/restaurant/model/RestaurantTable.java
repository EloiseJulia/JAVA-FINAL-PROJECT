package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurant_tables")
public class RestaurantTable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Table number within restaurant - not unique globally
    @NotNull
    @Column(name = "table_number", nullable = false)
    private Integer tableNumber;
    
    // Capacity validation prevents overbooking
    @Min(value = 1, message = "Table capacity must be at least 1")
    @Column(nullable = false)
    private Integer capacity;
    
    // Many-to-one with restaurant - cascade handled at restaurant level
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    // One-to-many with reservations - LAZY to avoid loading all reservations
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();
    
    public RestaurantTable() {
        // JPA requirement
    }
    
    public RestaurantTable(Integer tableNumber, Integer capacity, Restaurant restaurant) {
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
        this.tableNumber = tableNumber;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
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
    
    // Helper method to check if table can accommodate party size
    public boolean canAccommodate(Integer partySize) {
        return partySize != null && partySize > 0 && partySize <= capacity;
    }
    
    @Override
    public String toString() {
        return String.format("RestaurantTable{id=%d, number=%d, capacity=%d}", 
                           id, tableNumber, capacity);
    }
}
