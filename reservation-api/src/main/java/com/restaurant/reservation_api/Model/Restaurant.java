package com.restaurant.reservation_api.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Address is required")
    @Size(max = 200, message = "The address length cannot exceed 200 characters")
    private String address;

    @Column(nullable = false, length = 20)
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\+?[0-9\\- ]{7,20}$", message = "Phone format error, must be composed of numbers and less than 20 characters")
    private String phone;

    @Column(nullable = false)
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime; // 08:00

    @Column(nullable = false)
    @NotNull(message = "Closing time is required")
    private LocalTime closingTime; // 22:00

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DiningTable> tables;

    public Restaurant() {

    }

    public Restaurant(String name, String address, String phone, LocalTime openingTime, LocalTime closingTime) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        tables = new ArrayList<>();
    }

    public List<DiningTable> getTables() {
        return tables;
    }

    public void setTables(List<DiningTable> tables) {
        this.tables = tables;
    }

    public Restaurant addTable(Integer capacity, Integer table_number) {
        new DiningTable(capacity, table_number, this);
        return this;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

}
