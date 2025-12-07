package com.resturant.reservation_api.model;

import com.resturant.reservation_api.model.enums.TableStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@jakarta.persistence.Table(name = "restaurant")
public class Restaurant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Restaurant name cannot be empty")
    @Size(max = 100, message = "Restaurant name cannot exceed 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Size(max = 200, message = "Address cannot exceed 200 characters")
    @Column(name = "address", length = 200)
    private String address;
    
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    @Column(name = "phone", length = 20)
    private String phone;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "capacity", nullable = false)
    private int capacity;
    
    @NotNull(message = "Opening time cannot be empty")
    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;
    
    @NotNull(message = "Closing time cannot be empty")
    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;
    
    // One-to-many relationship: one restaurant has multiple tables
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Table> tables = new ArrayList<>();
    
    // One-to-many relationship: one restaurant has multiple reservations
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();
    
    public Restaurant() {}
    
    public Restaurant(String name, String address, String phone, String description, 
                     int capacity, LocalTime openTime, LocalTime closeTime) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.description = description;
        this.capacity = capacity;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }
    
    /**
     * Check if the specified time is within operating hours
     */
    public boolean isWithinOperatingHours(LocalTime time) {
        return !time.isBefore(openTime) && !time.isAfter(closeTime);
    }
    
    /**
     * Check if the restaurant is open at the specified date and time
     */
    public boolean isOpenAt(java.time.LocalDateTime dateTime) {
        return isWithinOperatingHours(dateTime.toLocalTime());
    }
    
    /**
     * Get operating duration in minutes
     */
    public int getOperatingMinutes() {
        return (int) java.time.Duration.between(openTime, closeTime).toMinutes();
    }
    
    /**
     * Add table to restaurant
     */
    public void addTable(Table table) {
        tables.add(table);
        table.setRestaurant(this);
        updateCapacity();
    }
    
    /**
     * Remove table from restaurant
     */
    public void removeTable(Table table) {
        tables.remove(table);
        table.setRestaurant(null);
        updateCapacity();
    }
    
    /**
     * Update restaurant total capacity based on tables
     */
    public void updateCapacity() {
        this.capacity = tables.stream()
                .mapToInt(Table::getCapacity)
                .sum();
    }
    
    /**
     * Get count of available tables
     */
    public long getAvailableTableCount() {
        return tables.stream()
                .filter(table -> table.getStatus() == TableStatus.AVAILABLE)
                .count();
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public LocalTime getOpenTime() {
        return openTime;
    }
    
    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }
    
    public LocalTime getCloseTime() {
        return closeTime;
    }
    
    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }
    
    public List<Table> getTables() {
        return new ArrayList<>(tables);
    }
    
    public void setTables(List<Table> tables) {
        this.tables = new ArrayList<>(tables);
    }
    
    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }
    
    public void setReservations(List<Reservation> reservations) {
        this.reservations = new ArrayList<>(reservations);
    }
    
    @Override
    public String toString() {
        return "Restaurant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                ", capacity=" + capacity +
                ", openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", tableCount=" + tables.size() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Restaurant that = (Restaurant) o;
        
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}