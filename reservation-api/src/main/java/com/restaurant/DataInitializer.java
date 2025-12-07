package com.restaurant;

import com.restaurant.entity.*;
import com.restaurant.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    @PostConstruct
    public void initData() {
        // Create a restaurant
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Baptiste Bistro");
        restaurant.setAddress("Paris");
        restaurant.setOpeningTime(LocalTime.of(11, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        restaurantRepository.save(restaurant);

        // Create tables
        TableEntity table1 = new TableEntity();
        table1.setTableNumber("A01");
        table1.setCapacity(6);
        table1.setRestaurant(restaurant);
        tableRepository.save(table1);

        TableEntity table2 = new TableEntity();
        table2.setTableNumber("B01");
        table2.setCapacity(4);
        table2.setRestaurant(restaurant);
        tableRepository.save(table2);

        // Create customers
        Customer customer1 = new Customer();
        customer1.setName("Alice");
        customer1.setEmail("alice@example.com");
        customerRepository.save(customer1);

        Customer customer2 = new Customer();
        customer2.setName("Bob");
        customer2.setEmail("bob@example.com");
        customerRepository.save(customer2);
    }
}