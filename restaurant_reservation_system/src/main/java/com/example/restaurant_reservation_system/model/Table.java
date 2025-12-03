package com.example.restaurant_reservation_system.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
//avoid one restaurant having the same tableNumber
@jakarta.persistence.Table(name = "tables", uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "tableNumber"}))
public class Table {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Min(1)
    private int capacity;

    @NotBlank
    private String tableNumber;

    // Constructors
    public Table() {}

    public Table(Restaurant restaurant, int capacity, String tableNumber) {
        this.restaurant = restaurant;
        this.capacity = capacity;
        this.tableNumber = tableNumber;
    }

    // Getters and Setters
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

    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getTableNumber() {
        return tableNumber;
    }
    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Table)) return false;
        Table table = (Table) o;
        return id != null && id.equals(table.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Table{id=" + id + ", tableNumber='" + tableNumber + "', capacity=" + capacity + "}";
    }
}
