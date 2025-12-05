package com.alex.restaurant.config;

import com.alex.restaurant.entity.*;
import com.alex.restaurant.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Override
    public void run(String... args) throws Exception {
        // FIXED: Use set methods (Lombok @Data generates them)
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Sample Restaurant");
        restaurant.setAddress("123 Main St");
        restaurant.setPhone("555-0123");
        restaurant.setOpeningStart(LocalTime.of(12, 0));
        restaurant.setOpeningEnd(LocalTime.of(22, 0));
        restaurant = restaurantRepository.save(restaurant);

        Table table = new Table();
        table.setTableNumber("Table 1");
        table.setCapacity(4);
        table.setRestaurant(restaurant);
        tableRepository.save(table);

        Customer customer = new Customer();
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john@example.com");
        customer.setPhone("1234567890");
        customerRepository.save(customer);

        System.out.println("Sample data initialized!");
    }
}