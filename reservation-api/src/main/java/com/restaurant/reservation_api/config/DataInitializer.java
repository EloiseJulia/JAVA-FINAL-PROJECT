package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.Role;
import com.restaurant.reservation_api.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/**
 * Initializes sample data on application startup if database is empty.
 * Creates sample customers, restaurants, tables, and default admin/user accounts.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CustomerRepository customerRepository,
                           RestaurantRepository restaurantRepository,
                           TableRepository tableRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        createSampleCustomers();
        Restaurant restaurant1 = createRestaurant("The Golden Spoon", "123 Main Street, City",
                "+1111111111", LocalTime.of(12, 0), LocalTime.of(22, 0));
        Restaurant restaurant2 = createRestaurant("Ocean View Bistro", "456 Beach Road, City",
                "+2222222222", LocalTime.of(11, 0), LocalTime.of(23, 0));
        Restaurant restaurant3 = createRestaurant("Mountain Peak Cafe", "789 Hill Avenue, City",
                "+3333333333", LocalTime.of(10, 0), LocalTime.of(21, 0));

        createTablesForRestaurant(restaurant1, new int[][]{{1, 2}, {2, 4}, {3, 6}, {4, 4}, {5, 8}});
        createTablesForRestaurant(restaurant2, new int[][]{{1, 2}, {2, 4}, {3, 6}, {4, 8}});
        createTablesForRestaurant(restaurant3, new int[][]{{1, 2}, {2, 4}, {3, 6}});

        createSampleUsers();
    }

    private void createSampleCustomers() {
        Customer customer1 = new Customer();
        customer1.setName("John Doe");
        customer1.setEmail("john.doe@example.com");
        customer1.setPhone("+1234567890");
        customerRepository.save(customer1);

        Customer customer2 = new Customer();
        customer2.setName("Jane Smith");
        customer2.setEmail("jane.smith@example.com");
        customer2.setPhone("+0987654321");
        customerRepository.save(customer2);
    }

    private Restaurant createRestaurant(String name, String address, String phone,
                                        LocalTime openingTime, LocalTime closingTime) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);
        restaurant.setOpeningTime(openingTime);
        restaurant.setClosingTime(closingTime);
        return restaurantRepository.save(restaurant);
    }

    private void createSampleUsers() {
        // Create admin user (no corresponding customer needed for admin)
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@restaurant.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        // Create user accounts that match customer emails
        // User for John Doe customer
        User johnUser = new User();
        johnUser.setUsername("johndoe");
        johnUser.setEmail("john.doe@example.com"); // Matches Customer email
        johnUser.setPassword(passwordEncoder.encode("user123"));
        johnUser.setRole(Role.USER);
        userRepository.save(johnUser);

        // User for Jane Smith customer
        User janeUser = new User();
        janeUser.setUsername("janesmith");
        janeUser.setEmail("jane.smith@example.com"); // Matches Customer email
        janeUser.setPassword(passwordEncoder.encode("user123"));
        janeUser.setRole(Role.USER);
        userRepository.save(janeUser);
    }

    private void createTablesForRestaurant(Restaurant restaurant, int[][] tableData) {
        for (int[] data : tableData) {
            Table table = new Table();
            table.setTableNumber(data[0]);
            table.setCapacity(data[1]);
            table.setRestaurant(restaurant);
            tableRepository.save(table);
        }
    }
}


