package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tables")
public class TableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer tableNumber;

    @Column(nullable = false)
    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @OneToMany(mappedBy = "tableEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations = new ArrayList<>();

    public TableEntity() {
    }

    public TableEntity(Long id, Integer tableNumber, Integer capacity,
            Restaurant restaurant, List<Reservation> reservations) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurant = restaurant;
        this.reservations = reservations;
    }

    // Builder: Easy for creating objects with required fields
    public static TableEntityBuilder builder() {
        return new TableEntityBuilder();
    }

    public static class TableEntityBuilder {
        private Long id;
        private Integer tableNumber;
        private Integer capacity;
        private Restaurant restaurant;
        private List<Reservation> reservations = new ArrayList<>();

        public TableEntityBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public TableEntityBuilder tableNumber(Integer tableNumber) {
            this.tableNumber = tableNumber;
            return this;
        }

        public TableEntityBuilder capacity(Integer capacity) {
            this.capacity = capacity;
            return this;
        }

        public TableEntityBuilder restaurant(Restaurant restaurant) {
            this.restaurant = restaurant;
            return this;
        }

        public TableEntityBuilder reservations(List<Reservation> reservations) {
            this.reservations = reservations;
            return this;
        }

        public TableEntity build() {
            return new TableEntity(id, tableNumber, capacity, restaurant, reservations);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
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

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    @Transient
    public boolean isAvailable() {
        return true;
    }
}
