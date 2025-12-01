package com.restaurant.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(unique = true)
    private String email;

    private String phone;

    @OneToMany(mappedBy = "customer")
    private List<Reservation> reservations;

    // userAccount (for JWT bonus) can be added later as OneToOne
}


