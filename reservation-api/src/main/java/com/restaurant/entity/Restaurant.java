package com.restaurant.entity;

import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.List;

@Entity
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String address;

    private String phone;

    private String city;

    private LocalTime openingTime;

    private LocalTime closingTime;

    @OneToMany(mappedBy = "restaurant")
    private List<DiningTable> tables;

    private Double averageRating;

    // getters and setters omitted for now – will be added with validation annotations in Phase 3
}


