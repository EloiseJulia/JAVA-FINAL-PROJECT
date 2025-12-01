package com.example.restaurant_reservation_system.model;

import jakarta.persistence.Id;

public class Customer {
    @Id
    private int id;

    private String name;

}
