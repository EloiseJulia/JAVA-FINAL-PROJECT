package com.restaurant.config;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    @Transactional
    public CommandLineRunner initData(
            RestaurantRepository restaurantRepository,
            RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository,
            ReservationRepository reservationRepository) {

        return args -> {
            System.out.println("Initializing test data...");

            Restaurant restaurant1 = new Restaurant(
                    "Le Bistro Parisien",
                    "123 Rue de la Paix, Paris",
                    LocalTime.of(11, 0),
                    LocalTime.of(23, 0));
            restaurant1.setPhone("+33-1-2345-6789");
            restaurant1.setDescription("Authentic French cuisine in the heart of Paris");
            restaurantRepository.save(restaurant1);

            Restaurant restaurant2 = new Restaurant(
                    "Tokyo Sushi Bar",
                    "456 Ginza Street, Tokyo",
                    LocalTime.of(12, 0),
                    LocalTime.of(22, 0));
            restaurant2.setPhone("+81-3-1234-5678");
            restaurant2.setDescription("Fresh sushi and traditional Japanese dishes");
            restaurantRepository.save(restaurant2);

            RestaurantTable table1 = new RestaurantTable("T01", 4, restaurant1);
            table1.setDescription("Window table with nice view");
            tableRepository.save(table1);

            RestaurantTable table2 = new RestaurantTable("T02", 2, restaurant1);
            table2.setDescription("Cozy corner table");
            tableRepository.save(table2);

            RestaurantTable table3 = new RestaurantTable("T03", 6, restaurant1);
            table3.setDescription("Large family table");
            tableRepository.save(table3);

            RestaurantTable table4 = new RestaurantTable("S01", 4, restaurant2);
            table4.setDescription("Sushi bar counter");
            tableRepository.save(table4);

            RestaurantTable table5 = new RestaurantTable("S02", 8, restaurant2);
            table5.setDescription("Private tatami room");
            tableRepository.save(table5);

            Customer customer1 = new Customer(
                    "John Smith",
                    "john.smith@example.com",
                    "+1-234-567-8900");
            customerRepository.save(customer1);

            Customer customer2 = new Customer(
                    "Emma Johnson",
                    "emma.johnson@example.com",
                    "+44-7911-123456");
            customerRepository.save(customer2);

            Customer customer3 = new Customer(
                    "Marco Chen",
                    "marco.chen@example.com",
                    "+86-138-0013-8000");
            customerRepository.save(customer3);

            Reservation reservation1 = new Reservation(
                    restaurant1,
                    table1,
                    customer1,
                    LocalDate.now().plusDays(1),
                    LocalTime.of(19, 0),
                    3);
            reservation1.setSpecialRequests("Birthday celebration");
            reservationRepository.save(reservation1);

            Reservation reservation2 = new Reservation(
                    restaurant1,
                    table2,
                    customer2,
                    LocalDate.now().plusDays(2),
                    LocalTime.of(20, 0),
                    2);
            reservation2.setStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation2);

            Reservation reservation3 = new Reservation(
                    restaurant2,
                    table4,
                    customer3,
                    LocalDate.now().plusDays(3),
                    LocalTime.of(18, 30),
                    4);
            reservation3.setStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation3);

            System.out.println("Test data initialized successfully!");
            System.out.println("Restaurants: " + restaurantRepository.count());
            System.out.println("Tables: " + tableRepository.count());
            System.out.println("Customers: " + customerRepository.count());
            System.out.println("Reservations: " + reservationRepository.count());
        };
    }
}