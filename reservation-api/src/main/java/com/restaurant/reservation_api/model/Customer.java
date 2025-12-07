package com.restaurant.reservation_api.model;

import com.restaurant.reservation_api.util.Constants;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = Constants.MAX_NAME_LENGTH)
    private String fullName;
    
    @Column(nullable = false, unique = true, length = Constants.EMAIL_MAX_LENGTH)
    private String email;
    
    @Column(length = Constants.PHONE_LENGTH)
    private String phone;
    
    @OneToMany(mappedBy = "customer", 
               cascade = CascadeType.ALL, 
               orphanRemoval = true)
    private List<Reservation> reservations = new ArrayList<>();
    
    public Customer() {}
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public List<Reservation> getReservations() {
        return reservations;
    }
    
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
    
    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        reservation.setCustomer(this);
    }
}