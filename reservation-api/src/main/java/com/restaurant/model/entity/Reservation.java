package com.restaurant.model.entity;

import com.restaurant.model.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @NotNull(message = "RestaurantTable is required")  // 更新消息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    private RestaurantTable restaurantTable;  // 更新为RestaurantTable

    @NotNull(message = "Reservation date is required")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    private ReservationStatus status = ReservationStatus.PENDING;

    // Getters/Setters (更新restaurantTable)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public RestaurantTable getRestaurantTable() { return restaurantTable; }  // 更新
    public void setRestaurantTable(RestaurantTable restaurantTable) { 
        this.restaurantTable = restaurantTable; 
        if (restaurantTable != null) restaurantTable.getReservations().add(this); 
    }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}