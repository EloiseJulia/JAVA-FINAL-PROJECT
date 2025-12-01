package com.restaurant.reservation_api.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;
import com.restaurant.reservation_api.util.Constants;

@Entity
@Table(name = "customers")
public class Customer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Full name is required")
    @Size(min = Constants.MIN_NAME_LENGTH, 
          max = Constants.MAX_NAME_LENGTH, 
          message = "Name must be between 2 and 100 characters")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = Constants.EMAIL_MAX_LENGTH, 
          message = "Email cannot exceed 100 characters")
    private String email;
    
    @Pattern(regexp = Constants.PHONE_REGEX, 
             message = "Invalid phone number format")
    private String phone;
    
    @OneToMany(mappedBy = "customer", 
               cascade = CascadeType.ALL, 
               orphanRemoval = true)
    private List<Reservation> reservations = new ArrayList<>();
    
    public Customer() {}
    
    // Getter 和 Setter 方法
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