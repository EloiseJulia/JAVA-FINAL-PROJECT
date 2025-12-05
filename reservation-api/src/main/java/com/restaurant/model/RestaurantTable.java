package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "restaurant_tables",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"table_number", "restaurant_id"},
            name = "uk_table_number_restaurant"
        )
    }
)
public class RestaurantTable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Table number is required")
    @Size(min = 1, max = 10, message = "Table number must be 1-10 characters")
    @Column(name = "table_number", nullable = false)
    private String tableNumber;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 50, message = "Capacity cannot exceed 50")
    @Column(name = "capacity", nullable = false)
    private Integer capacity;
    

    @Column(name = "table_area")
    private String area;
    
    @NotNull(message = "Restaurant is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    @OneToMany(
        mappedBy = "table", 
        cascade = {CascadeType.PERSIST, CascadeType.MERGE}, 
        fetch = FetchType.LAZY
    )
    private List<Reservation> reservations = new ArrayList<>();
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public RestaurantTable() {}
    
    public RestaurantTable(String tableNumber, Integer capacity, Restaurant restaurant) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurant = restaurant;
        this.isActive = true;
    }
    
    public boolean isAvailableForGuests(int numberOfGuests) {
        return isActive && capacity >= numberOfGuests;
    }
    
    public int getCurrentReservationCount() {
        return reservations != null ? reservations.size() : 0;
    }
    
    @Override
    public String toString() {
        return String.format("Table{id=%d, number='%s', capacity=%d}", 
            id, tableNumber, capacity);
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { 
        this.tableNumber = tableNumber; 
    }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { 
        if (capacity != null && capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity; 
    }
    
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { 
        this.restaurant = restaurant; 
    }
    
    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { 
        this.reservations = reservations; 
    }
    
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}