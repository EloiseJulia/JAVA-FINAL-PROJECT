package com.restaurant;

import com.restaurant.entity.Customer;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.entity.Role;
import com.restaurant.entity.UserAccount;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final UserAccountRepository userAccountRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RestaurantRepository restaurantRepository,
                           UserAccountRepository userAccountRepository,
                           CustomerRepository customerRepository,
                           PasswordEncoder passwordEncoder) {
        this.restaurantRepository = restaurantRepository;
        this.userAccountRepository = userAccountRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedCustomer();
        seedRestaurantWithTables();
        printHints();
    }

    private void seedUsers() {
        createUserIfMissing("admin@test.com", Role.ADMIN);
        createUserIfMissing("user@test.com", Role.USER);
    }

    private void createUserIfMissing(String email, Role role) {
        if (userAccountRepository.existsByEmail(email)) {
            return;
        }
        UserAccount account = new UserAccount();
        account.setEmail(email);
        account.setPassword(passwordEncoder.encode("password"));
        account.setRole(role);
        userAccountRepository.save(account);
    }

    private void seedCustomer() {
        if (customerRepository.findByEmail("user@test.com").isPresent()) {
            return;
        }
        Customer customer = new Customer();
        customer.setFirstName("Default");
        customer.setLastName("User");
        customer.setEmail("user@test.com");
        customer.setPhoneNumber("000-000-0000");
        customerRepository.save(customer);
    }

    private void seedRestaurantWithTables() {
        if (restaurantRepository.count() > 0) {
            return;
        }
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Professor's Choice Bistro");
        restaurant.setAddress("123 Grading Ave");
        restaurant.setPhoneNumber("555-0199");
        restaurant.setOpenTime(LocalTime.of(9, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        RestaurantTable t1 = new RestaurantTable();
        t1.setTableNumber(1);
        t1.setCapacity(4);
        restaurant.addTable(t1);

        RestaurantTable t2 = new RestaurantTable();
        t2.setTableNumber(2);
        t2.setCapacity(2);
        restaurant.addTable(t2);

        restaurantRepository.save(restaurant);
    }

    private void printHints() {
        System.out.println("\n=== Data Initialized ===");
        System.out.println("Default Admin: admin@test.com / password");
        System.out.println("Default User:  user@test.com  / password");
        System.out.println("Default Restaurant: Professor's Choice Bistro (opens 09:00, closes 22:00)");
        System.out.println("========================\n");
    }
}
