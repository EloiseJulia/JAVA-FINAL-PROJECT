package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static com.restaurant.reservation_api.util.ValidationConstants.*;

@Data
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Restaurant name is required")
    @Size(max = MAX_RESTAURANT_NAME_LENGTH, message = "Restaurant name cannot exceed " + MAX_RESTAURANT_NAME_LENGTH + " characters")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Restaurant address is required")
    @Size(max = MAX_RESTAURANT_ADDRESS_LENGTH, message = "Restaurant address cannot exceed " + MAX_RESTAURANT_ADDRESS_LENGTH + " characters")
    @Column(nullable = false)
    private String address;

    @NotBlank(message = "Restaurant phone number is required")
    @Pattern(regexp = PHONE_NUMBER_PATTERN, message = "Phone number must be " + MIN_PHONE_LENGTH + "-" + MAX_PHONE_LENGTH + " digits")
    @Column(nullable = false, length = MAX_PHONE_LENGTH)
    private String phone;

    @NotNull(message = "Opening time is required")
    @Column(nullable = false)
    private LocalTime openingTime;

    @NotNull(message = "Closing time is required")
    @Column(nullable = false)
    private LocalTime closingTime;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RestaurantTable> tables = new ArrayList<>();
}

