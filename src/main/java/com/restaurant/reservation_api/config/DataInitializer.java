package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    
    public DataInitializer(RestaurantRepository restaurantRepository,
                          CustomerRepository customerRepository) {
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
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
            "01-23-45-67-89",
            LocalTime.of(11, 0),
            LocalTime.of(23, 0)
        );
        
        RestaurantTable table1 = new RestaurantTable("T1", 2, restaurant1);
        RestaurantTable table2 = new RestaurantTable("T2", 4, restaurant1);
        RestaurantTable table3 = new RestaurantTable("T3", 4, restaurant1);
        RestaurantTable table4 = new RestaurantTable("T4", 6, restaurant1);
        RestaurantTable table5 = new RestaurantTable("T5", 8, restaurant1);
        
        restaurant1.getTables().add(table1);
        restaurant1.getTables().add(table2);
        restaurant1.getTables().add(table3);
        restaurant1.getTables().add(table4);
        restaurant1.getTables().add(table5);
        
        restaurantRepository.save(restaurant1);
        
        Restaurant restaurant2 = new Restaurant(
            "Bella Italia",
            "456 Oak Avenue, Rome",
            "06-12-34-56-78",
            LocalTime.of(12, 0),
            LocalTime.of(22, 30)
        );
        
        RestaurantTable table6 = new RestaurantTable("T1", 4, restaurant2);
        RestaurantTable table7 = new RestaurantTable("T2", 4, restaurant2);
        RestaurantTable table8 = new RestaurantTable("T3", 6, restaurant2);
        
        restaurant2.getTables().add(table6);
        restaurant2.getTables().add(table7);
        restaurant2.getTables().add(table8);
        
        restaurantRepository.save(restaurant2);
        
        Customer customer1 = new Customer(
            "John",
            "Doe",
            "john.doe@example.com",
            "1234567890"
        );
        customerRepository.save(customer1);
        
        Customer customer2 = new Customer(
            "Jane",
            "Smith",
            "jane.smith@example.com",
            "0987654321"
        );
        customerRepository.save(customer2);
    }
}

