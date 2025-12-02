// src/main/java/com/restaurant/reservation_api/model/Table.java
package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

@Entity
@jakarta.persistence.Table(name = "restaurant_table")
public class Table {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int tableNumber;
    @Min(1) private int capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    // getter & setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private int tableNumber, capacity;
        private Restaurant restaurant;
        public Builder tableNumber(int n) { this.tableNumber = n; return this; }
        public Builder capacity(int c) { this.capacity = c; return this; }
        public Builder restaurant(Restaurant r) { this.restaurant = r; return this; }
        public Table build() {
            Table t = new Table();
            t.tableNumber = tableNumber;
            t.capacity = capacity;
            t.restaurant = restaurant;
            return t;
        }
    }
}