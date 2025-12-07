package com.restaurant.config;

import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataLoader implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;

    public DataLoader(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public void run(String... args) {
        createSampleRestaurants();
    }

    private void createSampleRestaurants() {
        // Restaurant 1: Italian Restaurant
        Restaurant italian = new Restaurant(
                "La Bella Italia",
                "123 Main Street, Shanghai",
                "021-12345678",
                LocalTime.of(11, 0),
                LocalTime.of(22, 0)
        );
        italian.addTable(new RestaurantTable(1, 2));
        italian.addTable(new RestaurantTable(2, 4));
        italian.addTable(new RestaurantTable(3, 4));
        italian.addTable(new RestaurantTable(4, 6));
        italian.addTable(new RestaurantTable(5, 8));
        restaurantRepository.save(italian);

        // Restaurant 2: Chinese Restaurant
        Restaurant chinese = new Restaurant(
                "Golden Dragon",
                "456 Nanjing Road, Shanghai",
                "021-87654321",
                LocalTime.of(10, 0),
                LocalTime.of(21, 0)
        );
        chinese.addTable(new RestaurantTable(1, 4));
        chinese.addTable(new RestaurantTable(2, 4));
        chinese.addTable(new RestaurantTable(3, 6));
        chinese.addTable(new RestaurantTable(4, 8));
        chinese.addTable(new RestaurantTable(5, 10));
        restaurantRepository.save(chinese);

        // Restaurant 3: French Restaurant
        Restaurant french = new Restaurant(
                "Le Petit Paris",
                "789 French Concession, Shanghai",
                "021-11112222",
                LocalTime.of(12, 0),
                LocalTime.of(23, 0)
        );
        french.addTable(new RestaurantTable(1, 2));
        french.addTable(new RestaurantTable(2, 2));
        french.addTable(new RestaurantTable(3, 4));
        french.addTable(new RestaurantTable(4, 6));
        restaurantRepository.save(french);
    }
}
