package com.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "reservation_time", nullable = false)
    private LocalDateTime reservationTime;
    
    @Column(name = "number_of_guests", nullable = false)
    private Integer numberOfGuests;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;
    
    @Column(name = "special_requests")
    private String specialRequests;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public Reservation() {
        this.createdAt = LocalDateTime.now();
        this.status = ReservationStatus.PENDING;
    }
    
    public Reservation(LocalDateTime reservationTime, Integer numberOfGuests, 
                      Customer customer, RestaurantTable table) {
        this();
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.customer = customer;
        this.table = table;
    }
    
    // Getters and Setters
    public Long getId() { 
        return id; 
    }
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public LocalDateTime getReservationTime() {
        return reservationTime; 
    }
    public void setReservationTime(LocalDateTime reservationTime) { 
        this.reservationTime = reservationTime; 
    }
    
    public Integer getNumberOfGuests() { 
        return numberOfGuests; 
    }
    public void setNumberOfGuests(Integer numberOfGuests) { 
        this.numberOfGuests = numberOfGuests; 
    }
    
    public ReservationStatus getStatus() { 
        return status; 
    }
    public void setStatus(ReservationStatus status) { 
        this.status = status; 
    }
    
    public String getSpecialRequests() { 
        return specialRequests; 
    }
    public void setSpecialRequests(String specialRequests) { 
        this.specialRequests = specialRequests; 
    }
    
    public Customer getCustomer() { 
        return customer; 
    }
    public void setCustomer(Customer customer) { 
        this.customer = customer; 
    }
    
    public RestaurantTable getTable() { 
        return table; 
    }
    public void setTable(RestaurantTable table) { 
        this.table = table; 
    }
    
    public LocalDateTime getCreatedAt() { 
        return createdAt; 
    }
    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }
    
    public LocalDateTime getUpdatedAt() { 
        return updatedAt; 
    }
    public void setUpdatedAt(LocalDateTime updatedAt) { 
        this.updatedAt = updatedAt; 
    }
}
