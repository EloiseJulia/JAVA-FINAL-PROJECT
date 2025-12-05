package com.restaurant;

import com.restaurant.model.Customer;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalTime;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Restaurant Reservation API", version = "1.0", description = "Full API for reservations"))
public class ReservationApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReservationApiApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(CustomerRepository customerRepository, RestaurantRepository restaurantRepository, RestaurantTableRepository restaurantTableRepository) {
        return args -> {
            // Sample customer
            Customer customer = new Customer("John Doe", "john@example.com", "1234567890");
            customerRepository.save(customer);

            // Sample restaurant with tables (persistent on restart for testing)
            Restaurant restaurant = new Restaurant("Test Bistro", "123 Main St", LocalTime.of(12, 0), LocalTime.of(22, 0));
            restaurant = restaurantRepository.save(restaurant);

            restaurantTableRepository.save(new RestaurantTable(1, 4, restaurant));
            restaurantTableRepository.save(new RestaurantTable(2, 6, restaurant));
        };
    }
}