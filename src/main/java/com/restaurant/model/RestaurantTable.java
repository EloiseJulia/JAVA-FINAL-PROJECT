package com.restaurant.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class RestaurantTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tableNumber;
    private int capacity;

    @ManyToOne
    private Restaurant restaurant;
}