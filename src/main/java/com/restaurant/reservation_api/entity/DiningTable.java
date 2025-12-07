package com.restaurant.reservation_api.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.ToString;

@Table(name = "tb_dining_table")
@Entity
@Getter
public class DiningTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "table_id")
    private Integer tableId;

    @Column(name = "table_number", unique = true)
    @Pattern(regexp = "^\\d{6}$")
    private String tableNumber;

    @Column(name = "capacity")
    @Min(value = 1, message = "Table capacity must between 1 and 32")
    @Max(value = 32, message = "Table capacity must between 1 and 32")
    private Byte tableCapacity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "restaurant_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_dining_table_restaurant")
    )
    @ToString.Exclude
    private Restaurant restaurant;

    @OneToMany(
        mappedBy = "diningTable",
        cascade = {CascadeType.PERSIST, CascadeType.MERGE},
        fetch = FetchType.LAZY
    )
    @ToString.Exclude
    private List<Reservation> reservations;
}
