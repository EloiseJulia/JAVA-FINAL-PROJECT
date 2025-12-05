package com.restaurant.reservation_api.model;

import com.restaurant.reservation_api.util.Constants;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = Constants.MIN_NAME_LENGTH, max = Constants.MAX_NAME_LENGTH)
    @Column(nullable = false, length = Constants.MAX_NAME_LENGTH)
    private String name;
    
    @NotBlank
    @Column(nullable = false)
    private String address;
    
    @Pattern(regexp = Constants.PHONE_REGEX)
    @Column(length = Constants.PHONE_LENGTH)
    private String phone;
    
    @NotNull
    @Column(nullable = false)
    private LocalTime openingTime;
    
    @NotNull
    @Column(nullable = false)
    private LocalTime closingTime;
    
    @OneToMany(mappedBy = "restaurant", 
               cascade = CascadeType.ALL, 
               orphanRemoval = true)
    private List<RestaurantTable> tables = new ArrayList<>();
    
    public Restaurant() {}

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
    
    public List<RestaurantTable> getTables() {
        return tables;
    }
    
    public void setTables(List<RestaurantTable> tables) {
        this.tables = tables;
    }
    
    public void addTable(RestaurantTable table) {
        tables.add(table);
        table.setRestaurant(this);
    }
    
    public void removeTable(RestaurantTable table) {
        tables.remove(table);
        table.setRestaurant(null);
    }
}