package com.restaurant.reservation_api.model;



import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.restaurant.reservation_api.util.Constants;

@Entity
@Table(name = "restaurant_tables")
public class RestaurantTable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Table number is required")
    private String tableNumber;
    
    @Min(value = Constants.MIN_TABLE_CAPACITY, 
         message = "Capacity must be at least 1")
    @Max(value = Constants.MAX_TABLE_CAPACITY, 
         message = "Capacity cannot exceed 20")
    private Integer capacity;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;
    
    public RestaurantTable() {}
    
    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTableNumber() {
        return tableNumber;
    }
    
    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public Restaurant getRestaurant() {
        return restaurant;
    }
    
    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
}