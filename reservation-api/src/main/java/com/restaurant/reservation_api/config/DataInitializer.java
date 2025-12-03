package com.restaurant.reservation_api.config;

import java.time.LocalTime;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;

    public DataInitializer(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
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
    }
}
