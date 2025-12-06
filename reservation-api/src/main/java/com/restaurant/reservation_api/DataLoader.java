package com.restaurant.reservation_api;

import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.password:password123}")
    private String adminPassword;

    public DataLoader(RestaurantRepository r, CustomerRepository c, PasswordEncoder p) {
        this.restaurantRepository = r;
        this.customerRepository = c;
        this.passwordEncoder = p;
    }

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() == 0) {
            Restaurant r1 = new Restaurant();
            r1.setName("Italian Bistro");
            r1.setAddress("123 Pasta Lane");
            r1.setPhoneNumber("123-456-7890");
            r1.setOpeningTime(LocalTime.of(12, 0));
            r1.setClosingTime(LocalTime.of(22, 0));

            RestaurantTable t1 = new RestaurantTable();
            t1.setTableNumber(1);
            t1.setCapacity(2);
            t1.setRestaurant(r1);
            RestaurantTable t2 = new RestaurantTable();
            t2.setTableNumber(2);
            t2.setCapacity(4);
            t2.setRestaurant(r1);
            r1.setTables(List.of(t1, t2));
            restaurantRepository.save(r1);

            Customer c1 = new Customer();
            c1.setFirstName("John");
            c1.setLastName("Doe");
            c1.setEmail("john@test.com");
            c1.setPhoneNumber("555-0000");
            c1.setPassword(passwordEncoder.encode(adminPassword));
            c1.setRole(UserRole.ROLE_ADMIN.name());
            customerRepository.save(c1);
        }
    }
}