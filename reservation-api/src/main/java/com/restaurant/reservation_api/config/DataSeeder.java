package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalTime;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner initDatabase(RestaurantRepository restaurantRepo,
            TableRepository tableRepo,
            CustomerRepository customerRepo) {
        return args -> {
            // base data
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Pasta Paradise");
            restaurant.setAddress("123 Noodle St");
            restaurant.setPhoneNumber("555-0001");
            restaurant.setOpenTime(LocalTime.of(10, 0));
            restaurant.setCloseTime(LocalTime.of(22, 0));
            restaurantRepo.save(restaurant);

            RestaurantTable t1 = new RestaurantTable();
            t1.setTableNumber(1);
            t1.setCapacity(4);
            t1.setRestaurant(restaurant);
            tableRepo.save(t1);

            Customer customer = new Customer();
            customer.setFirstName("John");
            customer.setLastName("Doe");
            customer.setEmail("john@example.com");
            customer.setPhoneNumber("1234567890");
            customerRepo.save(customer);

            System.out.println("✅ is already now");
        };
    }
}
