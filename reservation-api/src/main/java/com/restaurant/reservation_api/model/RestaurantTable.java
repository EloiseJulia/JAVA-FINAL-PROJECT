package com.restaurant.reservation_api.model;

import com.restaurant.reservation_api.util.Constants;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "restaurant_tables")
public class RestaurantTable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = Constants.MIN_TABLE_NUMBER_LENGTH, 
          max = Constants.MAX_TABLE_NUMBER_LENGTH)
    @Column(nullable = false, length = Constants.MAX_TABLE_NUMBER_LENGTH)
    private String tableNumber;
    
    @NotNull
    @Min(Constants.MIN_TABLE_CAPACITY)
    @Max(Constants.MAX_TABLE_CAPACITY)
    @Column(nullable = false)
    private Integer capacity;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    
    public RestaurantTable() {}

    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(String tableNumber) {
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
}