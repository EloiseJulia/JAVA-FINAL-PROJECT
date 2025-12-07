package com.restaurant.config;

import com.restaurant.model.Customer;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public DataInitializer(RestaurantRepository restaurantRepository,
                          TableRepository tableRepository,
                          CustomerRepository customerRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        Restaurant restaurant1 = new Restaurant(
            "Le Gourmet",
            "123 Main Street, Paris",
            "+33-1-23-45-67-89",
            LocalTime.of(12, 0),
            LocalTime.of(22, 0)
        );
        restaurant1 = restaurantRepository.save(restaurant1);

        Table table1 = new Table(1, 4, restaurant1);
        Table table2 = new Table(2, 2, restaurant1);
        Table table3 = new Table(3, 6, restaurant1);
        Table table4 = new Table(4, 4, restaurant1);
        Table table5 = new Table(5, 2, restaurant1);

        tableRepository.save(table1);
        tableRepository.save(table2);
        tableRepository.save(table3);
        tableRepository.save(table4);
        tableRepository.save(table5);

        Restaurant restaurant2 = new Restaurant(
            "Bella Italia",
            "456 Food Avenue, Rome",
            "+39-06-12-34-56-78",
            LocalTime.of(11, 30),
            LocalTime.of(23, 0)
        );
        restaurant2 = restaurantRepository.save(restaurant2);

        Table table6 = new Table(1, 4, restaurant2);
        Table table7 = new Table(2, 2, restaurant2);
        Table table8 = new Table(3, 8, restaurant2);

        tableRepository.save(table6);
        tableRepository.save(table7);
        tableRepository.save(table8);

        Customer customer1 = new Customer(
            "John Doe",
            "john.doe@example.com",
            "1234567890"
        );
        customerRepository.save(customer1);

        Customer customer2 = new Customer(
            "Jane Smith",
            "jane.smith@example.com",
            "0987654321"
        );
        customerRepository.save(customer2);
    }
}

