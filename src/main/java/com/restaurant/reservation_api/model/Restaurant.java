package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String address;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private List<TableEntity> tables = new ArrayList<>();

    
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


    public LocalTime getOpenTime() {
        return openTime;
    }


    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }


    public LocalTime getCloseTime() {
        return closeTime;
    }


    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }


    public List<TableEntity> getTables() {
        return tables;
    }


    public void setTables(List<TableEntity> tables) {
        this.tables = tables;
    }


    // Helper method for bidirectional relationship
    public void addTable(TableEntity table) {
        tables.add(table);
        table.setRestaurant(this);
    }
}