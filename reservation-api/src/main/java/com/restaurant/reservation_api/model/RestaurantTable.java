package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import static com.restaurant.reservation_api.util.ValidationConstants.*;

@Data
@Entity
@Table(name = "restaurant_tables")
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Table number is required")
    @Size(max = MAX_TABLE_NUMBER_LENGTH, message = "Table number cannot exceed " + MAX_TABLE_NUMBER_LENGTH + " characters")
    @Column(nullable = false, unique = true)
    private String tableNumber;

    @NotNull(message = "Table capacity is required")
    @Min(value = MIN_TABLE_CAPACITY, message = "Table capacity must be at least " + MIN_TABLE_CAPACITY)
    @Column(nullable = false)
    private Integer capacity;

    @NotNull(message = "Table type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableType tableType;

    @NotNull(message = "Restaurant is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
}

