package com.alex.restaurant.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Restaurant name is required")
    private String name;

    private String address;

    private String phone;

    @NotNull(message = "Opening start time is required")
    private LocalTime openingStart;

    @NotNull(message = "Opening end time is required")
    private LocalTime openingEnd;
    @Builder.Default
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Table> tables = new ArrayList<>(); // FIXED: Initialize to avoid null; mappedBy = "restaurant" (exact
                                                    // match Table field)
}