package com.restaurant.reservation_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "dining_table")
public class TableModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identity
    @Column(nullable = false, unique = true)
    private String tableNumber; // table number

    @Column(nullable = false)
    private Integer capacity; // How many people can sit

    // restautant it belong to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Restaurant_id", nullable = false)
    private RestaurantModel restaurantModel;
}
