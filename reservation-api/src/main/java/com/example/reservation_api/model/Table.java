package com.example.reservation_api.model; 

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@jakarta.persistence.Table(name = "restaurant_table", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"restaurant_id", "tableNumber"}) 
})
public class Table {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(value = 1, message = "Table number must be positive")
    private Integer tableNumber; 

    @Min(value = 1, message = "Table capacity must be at least 1")
    private Integer capacity; // Max guests allowed

    // Many-to-One relationship with Restaurant (This is the owning side)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false) 
    @NotNull(message = "Table must belong to a restaurant")
    private Restaurant restaurant;
}