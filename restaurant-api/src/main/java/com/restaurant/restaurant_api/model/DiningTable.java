package com.restaurant.restaurant_api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DiningTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 餐厅内的桌号（不是主键）
    @NotNull(message = "Table number is required")
    private Integer tableNumber;

    @Min(value = 1, message = "Table capacity must be at least 1")
    private int capacity;

    // 多个桌子属于一个餐厅
    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    @JsonIgnore
    private Restaurant restaurant;

    // 一张桌子可以有多个预约
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations = new ArrayList<>();

    public DiningTable() {}

    public Long getId() { return id; }
    public Integer getTableNumber() { return tableNumber; }
    public int getCapacity() { return capacity; }
    public Restaurant getRestaurant() { return restaurant; }
    public List<Reservation> getReservations() { return reservations; }

    public void setTableNumber(Integer tableNumber) { this.tableNumber = tableNumber; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
}
