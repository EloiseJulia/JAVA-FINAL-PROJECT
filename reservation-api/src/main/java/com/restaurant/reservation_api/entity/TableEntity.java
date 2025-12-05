package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tables", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "restaurant_id", "table_number" })
})
public class TableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The table number cannot be blank")
    @Column(name = "table_number", nullable = false, length = 20)
    private String tableNumber;

    @NotBlank(message = "The description cannot be blank")
    @Column(name = "description", length = 100)
    private String description;

    @NotNull(message = "The capacity cannot be null")
    @Min(value = 1, message = "The capacity must be at least 1")
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "table_type", length = 20)
    private String tableType;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();

    public TableEntity() {
    }

    public TableEntity(String tableNumber, String description, Integer capacity,
            Restaurant restaurant) {
        this.tableNumber = tableNumber;
        this.description = description;
        this.capacity = capacity;
        this.restaurant = restaurant;
        this.isAvailable = true;
    }

    public TableEntity(String tableNumber, String description, Integer capacity,
            String tableType, Restaurant restaurant) {
        this.tableNumber = tableNumber;
        this.description = description;
        this.capacity = capacity;
        this.tableType = tableType;
        this.restaurant = restaurant;
        this.isAvailable = true;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getTableType() {
        return tableType;
    }

    public void setTableType(String tableType) {
        this.tableType = tableType;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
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

    public boolean isAvailableForReservation(Integer partySize) {
        return isAvailable && capacity >= partySize;
    }
}
