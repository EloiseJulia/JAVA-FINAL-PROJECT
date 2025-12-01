package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import com.restaurant.reservation_api.util.Constants;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Restaurant name is required")
    @Size(min = Constants.MIN_NAME_LENGTH, 
          max = Constants.MAX_NAME_LENGTH, 
          message = "Name must be between 2 and 100 characters")
    private String name;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    @Pattern(regexp = Constants.PHONE_REGEX, 
             message = "Invalid phone number format")
    private String phone;
    
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;
    
    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;
    
    @OneToMany(mappedBy = "restaurant", 
               cascade = CascadeType.ALL, 
               orphanRemoval = true)
    private List<RestaurantTable> tables = new ArrayList<>();
    
    public Restaurant() {}
    
    // Getter 和 Setter 方法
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