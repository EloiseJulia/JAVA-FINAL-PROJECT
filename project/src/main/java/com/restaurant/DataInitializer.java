package com.restaurant;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    @Override
    public void run(String... args) {
        // Initialize multiple restaurants
        Restaurant restaurant1 = createRestaurant(
                "Pasta Palace",
                "123 Food Street, New York",
                "555-0101",
                "11:30",
                "22:00"
        );

        Restaurant restaurant2 = createRestaurant(
                "Sushi Zen",
                "456 Ocean Avenue, Los Angeles",
                "555-0202",
                "12:00",
                "21:30"
        );

        Restaurant restaurant3 = createRestaurant(
                "Burger Hub",
                "789 Main Road, Chicago",
                "555-0303",
                "10:00",
                "23:00"
        );

        Restaurant restaurant4 = createRestaurant(
                "Pizza Corner",
                "101 Italian Street, Boston",
                "555-0404",
                "11:00",
                "22:30"
        );

        // Save restaurants
        Restaurant savedRestaurant1 = restaurantRepository.save(restaurant1);
        Restaurant savedRestaurant2 = restaurantRepository.save(restaurant2);
        Restaurant savedRestaurant3 = restaurantRepository.save(restaurant3);
        Restaurant savedRestaurant4 = restaurantRepository.save(restaurant4);

        // Initialize tables for each restaurant
        initializeTables(savedRestaurant1, "A", new int[]{2, 4, 4, 6, 8});
        initializeTables(savedRestaurant2, "S", new int[]{2, 2, 4, 4, 6});
        initializeTables(savedRestaurant3, "B", new int[]{2, 4, 6, 8, 10});
        initializeTables(savedRestaurant4, "P", new int[]{2, 4, 4, 6, 6});

        // Initialize customers
        Customer customer1 = createCustomer("Alice Johnson", "15551234567", "alice@example.com");
        Customer customer2 = createCustomer("Bob Williams", "15552345678", "bob@example.com");
        Customer customer3 = createCustomer("Carol Davis", "15553456789", "carol@example.com");
        Customer customer4 = createCustomer("David Miller", "15554567890", "david@example.com");
        Customer customer5 = createCustomer("Eva Wilson", "15555678901", "eva@example.com");

        customerRepository.saveAll(Arrays.asList(customer1, customer2, customer3, customer4, customer5));

        System.out.println("Data initialization completed!");
        System.out.println("Created: 4 restaurants, 20 tables, 5 customers");
    }

    private Restaurant createRestaurant(String name, String address, String phone,
                                        String openTime, String closeTime) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);
        restaurant.setOpenTime(openTime);
        restaurant.setCloseTime(closeTime);
        return restaurant;
    }

    private void initializeTables(Restaurant restaurant, String prefix, int[] capacities) {
        for (int i = 0; i < capacities.length; i++) {
            TableEntity table = new TableEntity();
            table.setTableNumber(prefix + (i + 1));
            table.setCapacity(capacities[i]);
            table.setRestaurant(restaurant);
            tableRepository.save(table);
        }
    }

    private Customer createCustomer(String name, String phone, String email) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setPhone(phone);
        customer.setEmail(email);
        return customer;
    }
}