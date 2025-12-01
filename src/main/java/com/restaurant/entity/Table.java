// src/main/java/com/restaurant/entity/Table.java
package com.restaurant.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@jakarta.persistence.Table(name = "restaurant_table") // "table" is a reserved word
public class Table {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    private int tableNumber;
    private int capacity;
    private boolean available;
}
