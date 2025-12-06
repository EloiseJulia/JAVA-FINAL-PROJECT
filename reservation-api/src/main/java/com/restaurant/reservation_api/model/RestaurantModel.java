package com.restaurant.reservation_api.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "restaurant")
public class RestaurantModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Basic info
    @Column(nullable = false, unique = true)
    private String name; // restaurant name

    @Column(nullable = false)
    private String address; // restaurant address

    private String phone; // restaurant phone

    // Operating hours
    @Column(nullable = false)
    private LocalTime openTime; // open

    @Column(nullable = false)
    private LocalTime closeTime; // close

    // Something to hold its tables
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<TableModel> tables = new ArrayList<>();
}