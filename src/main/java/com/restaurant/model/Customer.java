package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    private String firstName;
    
    @NotBlank
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    private String lastName;
    
    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String email;
    
    // Phone validation simplified - real app would use proper phone validation
    @Size(max = 20)
    @Column(length = 20)
    private String phone;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();
    
    public Customer() {
        // JPA requirement
    }
    
    public Customer(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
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
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public void addReservation(Reservation reservation) {
        if (reservation != null) {
            reservations.add(reservation);
            reservation.setCustomer(this);
        }
    }
    
    public void removeReservation(Reservation reservation) {
        if (reservation != null) {
            reservations.remove(reservation);
            reservation.setCustomer(null);
        }
    }
    
    @Override
    public String toString() {
        return String.format("Customer{id=%d, name='%s %s', email='%s'}", 
                           id, firstName, lastName, email);
    }
}
