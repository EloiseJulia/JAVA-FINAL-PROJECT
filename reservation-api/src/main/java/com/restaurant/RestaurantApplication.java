package com.restaurant;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalTime;

@SpringBootApplication
public class RestaurantApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(RestaurantRepository restaurantRepo,
                                   TableRepository tableRepo,
                                   CustomerRepository customerRepo,
                                   ReservationRepository reservationRepo) {
        return args -> {
            // Create restaurants
            Restaurant restaurant1 = new Restaurant(
                    "Le Gourmet",
                    "123 Main Street, Paris",
                    "+33-1-2345-6789",
                    LocalTime.of(12, 0),
                    LocalTime.of(22, 0)
            );
            restaurantRepo.save(restaurant1);

            Restaurant restaurant2 = new Restaurant(
                    "La Trattoria",
                    "456 Pizza Road, Rome",
                    "+39-06-1234-5678",
                    LocalTime.of(11, 30),
                    LocalTime.of(23, 0)
            );
            restaurantRepo.save(restaurant2);

            // Create tables for restaurant1
            RestaurantTable table1 = new RestaurantTable("T1", 2, restaurant1);
            RestaurantTable table2 = new RestaurantTable("T2", 4, restaurant1);
            RestaurantTable table3 = new RestaurantTable("T3", 6, restaurant1);
            RestaurantTable table4 = new RestaurantTable("T4", 8, restaurant1);
            tableRepo.save(table1);
            tableRepo.save(table2);
            tableRepo.save(table3);
            tableRepo.save(table4);

            // Create tables for restaurant2
            RestaurantTable table5 = new RestaurantTable("A1", 2, restaurant2);
            RestaurantTable table6 = new RestaurantTable("A2", 4, restaurant2);
            RestaurantTable table7 = new RestaurantTable("B1", 6, restaurant2);
            tableRepo.save(table5);
            tableRepo.save(table6);
            tableRepo.save(table7);

            // Create customers
            Customer customer1 = new Customer(
                    "John",
                    "Doe",
                    "john.doe@email.com",
                    "+1-555-0101"
            );
            customerRepo.save(customer1);

            Customer customer2 = new Customer(
                    "Jane",
                    "Smith",
                    "jane.smith@email.com",
                    "+1-555-0102"
            );
            customerRepo.save(customer2);

            Customer customer3 = new Customer(
                    "Bob",
                    "Johnson",
                    "bob.johnson@email.com",
                    "+1-555-0103"
            );
            customerRepo.save(customer3);

            System.out.println("✅ Sample data created successfully!");
            System.out.println("👨‍🍳 Restaurants: 2");
            System.out.println("🍽️ Tables: 7");
            System.out.println("👥 Customers: 3");
            System.out.println("🚀 Application ready at: http://localhost:8080");
            System.out.println("📊 H2 Console: http://localhost:8080/h2-console");
        };
    }
}