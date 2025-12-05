package com.restaurant.reservation_api.entity;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.ToString;

@Table(name = "tb_restaurant")
@Entity
@Getter
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "restaurant_id")
    private Integer restaurantId;

    @Column(name = "restaurant_name")
    @Length(min = 1, max = 20, message = "Length must between 1 and 20 characters")
    private String restaurantName;

    @Column(name = "address")
    @Length(min = 5, max = 100, message = "Length must between 5 and 100 characters")
    private String restaurantAddress;

    @Column(name = "phone")
    @Pattern(regexp = "[0-9]{3,4}-[0-9]{7,8}", message = "Invalid China Phone")
    private String restaurantPhone;

    @Column(name = "open_time", columnDefinition = "TIME", nullable = false)
    @NotNull(message = "Invalid open time")
    private LocalTime openTime;

    @Column(name = "close_time", columnDefinition = "TIME", nullable = false)
    @NotNull(message = "Invalid close time")
    private LocalTime closeTime;

    @Column(name = "is_cross_day")
    private Boolean isCrossDay = false;

    @OneToMany(
        mappedBy = "restaurant",
        cascade = {CascadeType.PERSIST, CascadeType.MERGE},
        fetch = FetchType.LAZY
    )
    @ToString.Exclude
    private List<DiningTable> diningTables = new ArrayList<>();
}
