package com.resturant.reservation_api.model;

import com.resturant.reservation_api.model.enums.TableStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@jakarta.persistence.Table(name = "restaurant_table")
public class Table {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Table number cannot be empty")
    @Min(value = 1, message = "Table number must be greater than 0")
    @Column(name = "table_number", nullable = false)
    private int tableNumber;
    
    @NotNull(message = "Table capacity cannot be empty")
    @Min(value = 1, message = "Table capacity must be greater than 0")
    @Column(name = "capacity", nullable = false)
    private int capacity;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TableStatus status = TableStatus.AVAILABLE;
    
    // Many-to-one relationship: multiple tables belong to one restaurant
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    // One-to-many relationship: one table can have multiple reservations
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<Reservation> reservations = new java.util.ArrayList<>();
    
    // Default constructor
    public Table() {}
    
    // Constructor with parameters
    public Table(int tableNumber, int capacity, TableStatus status) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = status;
    }
    
    public Table(int tableNumber, int capacity) {
        this(tableNumber, capacity, TableStatus.AVAILABLE);
    }
    
    /**
     * Check if table can accommodate the specified party size
     */
    public boolean canAccommodate(int partySize) {
        return partySize <= capacity && status == TableStatus.AVAILABLE;
    }
    
    /**
     * Mark table as available
     */
    public void markAsAvailable() {
        this.status = TableStatus.AVAILABLE;
    }
    
    /**
     * Mark table as reserved
     */
    public void markAsReserved() {
        this.status = TableStatus.RESERVED;
    }
    
    /**
     * Mark table as occupied
     */
    public void markAsOccupied() {
        this.status = TableStatus.OCCUPIED;
    }
    
    /**
     * Mark table as under maintenance
     */
    public void markAsMaintenance() {
        this.status = TableStatus.MAINTENANCE;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public int getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public TableStatus getStatus() {
        return status;
    }
    
    public void setStatus(TableStatus status) {
        this.status = status;
    }
    
    public Restaurant getRestaurant() {
        return restaurant;
    }
    
    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
    
    public java.util.List<Reservation> getReservations() {
        return new java.util.ArrayList<>(reservations);
    }
    
    public void setReservations(java.util.List<Reservation> reservations) {
        this.reservations = new java.util.ArrayList<>(reservations);
    }
    
    @Override
    public String toString() {
        return "Table{" +
                "id=" + id +
                ", tableNumber=" + tableNumber +
                ", capacity=" + capacity +
                ", status=" + status +
                ", restaurantId=" + (restaurant != null ? restaurant.getId() : null) +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Table table = (Table) o;
        
        return id != null && id.equals(table.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}