package com.restaurant.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_ADDRESS_LENGTH = 200;
    public static final int MIN_PHONE_DIGITS = 10;
    public static final int MAX_PHONE_DIGITS = 15;
    public static final int PHONE_DB_LENGTH = 15;
    public static final int MAX_DESCRIPTION_LENGTH = 500;
    public static final int DEFAULT_MAX_CAPACITY = 0;

    public static final String ERROR_RESTAURANT_NAME_REQUIRED = "Restaurant name is required";
    public static final String ERROR_ADDRESS_REQUIRED = "Address is required";
    public static final String ERROR_PHONE_NUMBER_FORMAT = "Phone number must be " + MIN_PHONE_DIGITS + "-" + MAX_PHONE_DIGITS + " digits";
    
    public static final String PHONE_PATTERN = "^\\+?[0-9]{" + MIN_PHONE_DIGITS + "," + MAX_PHONE_DIGITS + "}$";
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = ERROR_RESTAURANT_NAME_REQUIRED)
    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;
    
    @NotBlank(message = ERROR_ADDRESS_REQUIRED)
    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String address;
    
    @Pattern(regexp = PHONE_PATTERN, message = ERROR_PHONE_NUMBER_FORMAT)
    @Column(length = PHONE_DB_LENGTH)
    private String phone;
    
    @Column(name = "opening_time", nullable = false)
    private LocalTime openingTime;
    
    @Column(name = "closing_time", nullable = false)
    private LocalTime closingTime;
    
    @Column(name = "description", length = MAX_DESCRIPTION_LENGTH)
    private String description;
    
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RestaurantTable> tables = new ArrayList<>();
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    // Constructors
    public Restaurant() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    public Restaurant(String name, String address, String phone, 
                     LocalTime openingTime, LocalTime closingTime, String description) {
        this();
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.description = description;
    }
    
    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    // Helper methods
    public void addTable(RestaurantTable table) {
        tables.add(table);
        table.setRestaurant(this);
    }
    
    public void removeTable(RestaurantTable table) {
        tables.remove(table);
        table.setRestaurant(null);
    }
    
    public boolean isOpenAt(LocalTime time) {
        return !time.isBefore(openingTime) && !time.isAfter(closingTime);
    }
    
    public Integer getMaxTableCapacity() {
        return tables.stream()
            .map(RestaurantTable::getCapacity)
            .max(Comparator.naturalOrder())
            .orElse(DEFAULT_MAX_CAPACITY);
    }
    
    public Integer getTotalSeats() {
        return tables.stream()
            .mapToInt(RestaurantTable::getCapacity)
            .sum();
    }
    
    // Getters and Setters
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public List<RestaurantTable> getTables() {
        return tables;
    }
    
    public void setTables(List<RestaurantTable> tables) {
        this.tables = tables;
    }
    
    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "Restaurant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                ", openingTime=" + openingTime +
                ", closingTime=" + closingTime +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Restaurant that = (Restaurant) o;
        
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (name != null ? !name.equals(that.name) : that.name != null) return false;
        return phone != null ? phone.equals(that.phone) : that.phone == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (phone != null ? phone.hashCode() : 0);
        return result;
    }
}