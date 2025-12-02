package com.restaurant.config;

import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    
    public DataInitializer(RestaurantRepository restaurantRepository, TableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }
    
    @Override
    public void run(String... args) {
        if (restaurantRepository.count() == 0) {
            initializeData();
        }
    }
    
    private void initializeData() {
        Restaurant restaurant1 = new Restaurant(
            "Le Gourmet",
            "123 Main Street, Paris",
            "+33-1-2345-6789",
            LocalTime.of(12, 0),
            LocalTime.of(22, 0)
        );
        restaurant1 = restaurantRepository.save(restaurant1);
        
        createTablesForRestaurant(restaurant1, 1, 4, 2);
        createTablesForRestaurant(restaurant1, 5, 6, 4);
        createTablesForRestaurant(restaurant1, 7, 8, 6);
        
        Restaurant restaurant2 = new Restaurant(
            "Bella Italia",
            "456 Oak Avenue, Lyon",
            "+33-4-5678-9012",
            LocalTime.of(11, 30),
            LocalTime.of(23, 0)
        );
        restaurant2 = restaurantRepository.save(restaurant2);
        
        createTablesForRestaurant(restaurant2, 1, 3, 2);
        createTablesForRestaurant(restaurant2, 4, 5, 4);
        createTablesForRestaurant(restaurant2, 6, 6, 8);
    }
    
    private void createTablesForRestaurant(Restaurant restaurant, int start, int end, int capacity) {
        for (int i = start; i <= end; i++) {
            Table table = new Table(i, capacity, restaurant);
            tableRepository.save(table);
        }
    }
}

