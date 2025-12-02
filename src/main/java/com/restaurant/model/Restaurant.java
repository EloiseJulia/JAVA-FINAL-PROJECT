package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Increased from 50 to 100 chars after truncation issues
    @NotBlank
    @Size(min = 2, max = 100)
    @Column(nullable = false, length = 100)
    private String name;
    
    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String address;
    
    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String city;
    
    // Using LocalTime to avoid string parsing issues
    @NotNull
    @Column(name = "opening_time", nullable = false)
    private LocalTime openingTime;
    
    @NotNull
    @Column(name = "closing_time", nullable = false)
    private LocalTime closingTime;
    
    // LAZY fetch to prevent N+1 queries
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RestaurantTable> tables = new ArrayList<>();
    
    public Restaurant() {
        // JPA requires no-arg constructor
    }
    
    public Restaurant(String name, String address, String city, LocalTime openingTime, LocalTime closingTime) {
        this.name = name;
        this.address = address;
        this.city = city;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public LocalTime getOpeningTime() {
        return openingTime;
    }
    
    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }
    
    public LocalTime getClosingTime() {
        return closingTime;
    }
    
    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
    
    public List<RestaurantTable> getTables() {
        return tables;
    }
    
    public void setTables(List<RestaurantTable> tables) {
        this.tables = tables;
    }
    
    // Maintain bidirectional relationship
    public void addTable(RestaurantTable table) {
        if (table != null) {
            tables.add(table);
            table.setRestaurant(this);
        }
    }
    
    public void removeTable(RestaurantTable table) {
        if (table != null) {
            tables.remove(table);
            table.setRestaurant(null);
        }
    }
    
    @Override
    public String toString() {
        return String.format("Restaurant{id=%d, name='%s', city='%s'}", id, name, city);
    }
    
    public boolean isOpenAt(LocalTime time) {
        return !time.isBefore(openingTime) && !time.isAfter(closingTime);
    }
    
    public boolean isOpenDuring(LocalTime startTime, LocalTime endTime) {
        return !startTime.isBefore(openingTime) && !endTime.isAfter(closingTime);
    }
}
