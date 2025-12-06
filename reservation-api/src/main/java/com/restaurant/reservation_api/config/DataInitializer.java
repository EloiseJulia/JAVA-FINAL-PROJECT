package com.restaurant.reservation_api.config;

import java.time.LocalTime;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.restaurant.reservation_api.enums.Role;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RestaurantRepository restaurantRepository, CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (restaurantRepository.count() == 0) {
            Restaurant restaurant = new Restaurant(
                    "Pasta Palace",
                    "123 Main St",
                    "555-0199",
                    "Best Italian food in town",
                    LocalTime.of(10, 0),
                    LocalTime.of(22, 0));

            RestaurantTable t1 = new RestaurantTable("A1", 2, restaurant);
            RestaurantTable t2 = new RestaurantTable("A2", 4, restaurant);
            RestaurantTable t3 = new RestaurantTable("B1", 6, restaurant);

            restaurant.setTables(Arrays.asList(t1, t2, t3));

            restaurantRepository.save(restaurant);

            System.out.println("✅ Data initialized: Created restaurant 'Pasta Palace' with 3 tables.");
        }

        if (customerRepository.findByEmail("admin@restaurant.com").isEmpty()) {
            Customer admin = new Customer();
            admin.setUserName("Super Admin");
            admin.setEmail("admin@restaurant.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);

            customerRepository.save(admin);
            System.out.println("✅ Data initialized: Admin user created (admin@restaurant.com / admin123).");
        }

        if (customerRepository.findByEmail("test@student.com").isEmpty()) {
            Customer customer = new Customer();
            customer.setUserName("Test Customer");
            customer.setEmail("test@student.com");
            customer.setPassword(passwordEncoder.encode("password123"));
            customer.setRole(Role.CUSTOMER);

            customerRepository.save(customer);
            System.out.println("✅ Data initialized: Customer user created (test@student.com / password123).");
        }
    }
}