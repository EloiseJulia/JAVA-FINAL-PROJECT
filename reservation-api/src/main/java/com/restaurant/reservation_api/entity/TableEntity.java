package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "restaurant_table")
@Data
public class TableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private int capacity;

    private String tableNumber;
}