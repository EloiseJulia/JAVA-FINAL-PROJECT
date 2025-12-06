package com.restaurant.config;

import com.restaurant.model.Customer;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/**
 * Initializes sample data for testing and demonstration purposes.
 * This runs automatically when the application starts.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;

    public DataInitializer(RestaurantRepository restaurantRepository,
                          CustomerRepository customerRepository) {
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        initializeRestaurants();
        initializeCustomers();
        System.out.println("Sample data initialized successfully!");
    }

    private void initializeRestaurants() {
        // Restaurant 1: Italian Restaurant
        Restaurant italian = new Restaurant();
        italian.setName("Bella Italia");
        italian.setAddress("123 Main Street, Downtown");
        italian.setPhone("021-12345678");
        italian.setDescription("Authentic Italian cuisine with a modern twist");
        italian.setOpeningTime(LocalTime.of(11, 0));
        italian.setClosingTime(LocalTime.of(22, 0));
        
        addTablesToRestaurant(italian, 5);
        restaurantRepository.save(italian);

        // Restaurant 2: Chinese Restaurant
        Restaurant chinese = new Restaurant();
        chinese.setName("Golden Dragon");
        chinese.setAddress("456 Food Street, Chinatown");
        chinese.setPhone("021-87654321");
        chinese.setDescription("Traditional Chinese dishes from various regions");
        chinese.setOpeningTime(LocalTime.of(10, 0));
        chinese.setClosingTime(LocalTime.of(21, 0));
        
        addTablesToRestaurant(chinese, 8);
        restaurantRepository.save(chinese);

        // Restaurant 3: French Restaurant
        Restaurant french = new Restaurant();
        french.setName("Le Petit Paris");
        french.setAddress("789 Elegant Avenue, French Quarter");
        french.setPhone("021-11112222");
        french.setDescription("Fine French dining experience");
        french.setOpeningTime(LocalTime.of(12, 0));
        french.setClosingTime(LocalTime.of(23, 0));
        
        addTablesToRestaurant(french, 6);
        restaurantRepository.save(french);
    }

    private void addTablesToRestaurant(Restaurant restaurant, int numberOfTables) {
        int[] capacities = {2, 2, 4, 4, 6, 6, 8, 10};
        
        for (int i = 1; i <= numberOfTables; i++) {
            RestaurantTable table = new RestaurantTable();
            table.setTableNumber("T" + String.format("%02d", i));
            table.setCapacity(capacities[(i - 1) % capacities.length]);
            restaurant.addTable(table);
        }
    }

    private void initializeCustomers() {
        Customer customer1 = new Customer();
        customer1.setName("John Smith");
        customer1.setEmail("john.smith@example.com");
        customer1.setPhone("13800138001");
        customerRepository.save(customer1);

        Customer customer2 = new Customer();
        customer2.setName("Jane Doe");
        customer2.setEmail("jane.doe@example.com");
        customer2.setPhone("13800138002");
        customerRepository.save(customer2);

        Customer customer3 = new Customer();
        customer3.setName("Bob Wilson");
        customer3.setEmail("bob.wilson@example.com");
        customer3.setPhone("13800138003");
        customerRepository.save(customer3);
    }
}
