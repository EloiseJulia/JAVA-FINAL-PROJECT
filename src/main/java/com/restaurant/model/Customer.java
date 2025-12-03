package com.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Size(min = 8, max = 20, message = "Phone number must be between 8 and 20 characters")
    private String phone;

    // Relationship: One Customer can have many Reservations
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations;

    // JPA requires a default constructor
    public Customer() {
    }

    // -----------------------------------------------------------------
    // 解决方案：添加完整的 GETTERS 和 SETTERS (Setters 解决了您的错误)
    // -----------------------------------------------------------------

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    // Setters (解决 setName(String) is undefined 的错误)
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) { // <-- 必须有这个方法
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
}