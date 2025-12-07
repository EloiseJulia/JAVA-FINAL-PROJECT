package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.DiningTable;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;

@Configuration
public class DatabaseSetup {

    @Bean
    public CommandLineRunner initDatabase(RestaurantRepository restaurantRepository,
            CustomerRepository customerRepository) {
        return args -> {
            if (restaurantRepository.count() == 0) {

                Restaurant restaurant1 = new Restaurant(
                        "Gourmet Haven",
                        "123 Culinary Blvd",
                        "555-0199",
                        LocalTime.of(12, 0),
                        LocalTime.of(22, 0));

                restaurant1.addDiningTable(new DiningTable(1, 6, restaurant1));
                restaurant1.addDiningTable(new DiningTable(2, 4, restaurant1));
                restaurant1.addDiningTable(new DiningTable(3, 2, restaurant1));
                restaurant1.addDiningTable(new DiningTable(4, 2, restaurant1));

                restaurantRepository.save(restaurant1);

                Restaurant restaurant2 = new Restaurant(
                        "Pasta Palace",
                        "456 Noodle St",
                        "555-0200",
                        LocalTime.of(10, 0),
                        LocalTime.of(20, 0));

                restaurant2.addDiningTable(new DiningTable(101, 4, restaurant2)); // Table #101
                restaurant2.addDiningTable(new DiningTable(102, 4, restaurant2)); // Table #102

                restaurantRepository.save(restaurant2);

                System.out.println("✅ DatabaseSetup: 2 Restaurants created with explicit table numbers.");

                if (customerRepository.count() == 0) {
                    Customer vipUser = new Customer("John VIP", "vip@test.com", "111-222-3333");
                    customerRepository.save(vipUser);
                    System.out.println("✅ DatabaseSetup: VIP Customer created.");
                }
            }
        };
    }
}