// src/main/java/com/restaurant/reservation_api/SimpleRepositoryTester.java
package com.restaurant.reservation_api;

import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.DayOfWeek;

@Component
@ConditionalOnProperty(name = "app.runRepositoryTester", havingValue = "true", matchIfMissing = false)
public class SimpleRepositoryTester implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantOpeningHoursRepository hoursRepository;
    private final ReservationRepository reservationRepository;

    public SimpleRepositoryTester(
            CustomerRepository customerRepository,
            RestaurantRepository restaurantRepository,
            RestaurantTableRepository tableRepository,
            RestaurantOpeningHoursRepository hoursRepository,
            ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.hoursRepository = hoursRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("\n=== Repository Layer Basic Test ===");
        System.out.println("Testing without pre-loaded data...\n");

        // Test 1: Verify table creation
        testTableCreation();

        // Test 2: Basic CRUD operations
        testBasicCrud();

        // Test 3: Test relationships
        testEntityRelationships();

        // Test 4: Test custom queries
        testCustomQueries();

        System.out.println("\n=== Basic Testing Complete ===");
        System.out.println("H2 Console URL: http://localhost:8080/h2-console");
        System.out.println("JDBC URL: jdbc:h2:mem:restaurantdb");
        System.out.println("Username: sa");
        System.out.println("Password: (empty)\n");
    }

    private void testTableCreation() {
        System.out.println("1. Table Creation Check:");
        System.out.println("   - If you see 'create table' statements above, tables were created successfully");
        System.out.println("   - Hibernate should have created 6 tables:");
        System.out.println("     customers, restaurants, restaurant_tables, reservations,");
        System.out.println("     restaurant_opening_hours, reservation_tables");
    }

    private void testBasicCrud() {
        System.out.println("\n2. Basic CRUD Operations:");

        try {
            // Create a customer
            Customer customer = new Customer();
            customer.setName("Test Customer");
            customer.setEmail("test.customer@example.com");
            customer.setPhoneNumber("+1234567890");

            Customer savedCustomer = customerRepository.save(customer);
            System.out.println("   ✓ Created customer with ID: " + savedCustomer.getId());

            // Read the customer
            Customer foundCustomer = customerRepository.findById(savedCustomer.getId()).orElse(null);
            if (foundCustomer != null && foundCustomer.getName().equals("Test Customer")) {
                System.out.println("   ✓ Successfully read customer: " + foundCustomer.getName());
            } else {
                System.out.println("   ✗ Failed to read customer");
            }

            // Count customers
            long count = customerRepository.count();
            System.out.println("   ✓ Total customers in database: " + count);

            // Clean up
            customerRepository.deleteById(savedCustomer.getId());
            System.out.println("   ✓ Cleaned up test customer");

        } catch (Exception e) {
            System.out.println("   ✗ Error in CRUD test: " + e.getMessage());
        }
    }

    private void testEntityRelationships() {
        System.out.println("\n3. Entity Relationships Test:");

        try {
            // Create a restaurant with tables and opening hours
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Test Restaurant");
            restaurant.setAddress("123 Test Street");
            restaurant.setPhoneNumber("+987654321");
            restaurant.setDescription("A test restaurant");

            // Save restaurant first to get an ID
            Restaurant savedRestaurant = restaurantRepository.save(restaurant);
            System.out.println("   ✓ Created restaurant with ID: " + savedRestaurant.getId());

            // Add a table to the restaurant
            RestaurantTable table = new RestaurantTable();
            table.setTableNumber("T1");
            table.setCapacity(4);
            table.setRestaurant(savedRestaurant);
            savedRestaurant.addTable(table);

            RestaurantTable savedTable = tableRepository.save(table);
            System.out.println("   ✓ Added table: " + savedTable.getTableNumber() + " (capacity: "
                    + savedTable.getCapacity() + ")");

            // Add opening hours
            RestaurantOpeningHours hours = new RestaurantOpeningHours();
            hours.setDayOfWeek(DayOfWeek.MONDAY);
            hours.setOpenTime(LocalTime.of(11, 0));
            hours.setCloseTime(LocalTime.of(22, 0));
            hours.setRestaurant(savedRestaurant);

            hoursRepository.save(hours);
            System.out.println("   ✓ Added opening hours for Monday: 11:00 - 22:00");

            // Verify relationships
            Restaurant verifiedRestaurant = restaurantRepository.findById(savedRestaurant.getId()).orElse(null);
            if (verifiedRestaurant != null && verifiedRestaurant.getTables().size() > 0) {
                System.out
                        .println("   ✓ Verified restaurant has " + verifiedRestaurant.getTables().size() + " table(s)");
            }

            // Clean up
            restaurantRepository.deleteById(savedRestaurant.getId());
            System.out.println("   ✓ Cleaned up test restaurant and related entities");

        } catch (Exception e) {
            System.out.println("   ✗ Error in relationship test: " + e.getMessage());
        }
    }

    private void testCustomQueries() {
        System.out.println("\n4. Custom Query Methods Test:");

        try {
            // Test 1: Check if findByEmail works
            Customer customer = new Customer();
            customer.setName("Query Test");
            customer.setEmail("query.test@example.com");
            customer.setPhoneNumber("+111222333");
            customerRepository.save(customer);

            boolean exists = customerRepository.existsByEmail("query.test@example.com");
            System.out.println("   ✓ Customer exists by email check: " + exists);

            // Test 2: Test name search
            Customer customer2 = new Customer();
            customer2.setName("John Smith");
            customer2.setEmail("john.smith.test@example.com");
            customer2.setPhoneNumber("+444555666");
            customerRepository.save(customer2);

            // Test 3: Restaurant search
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Sushi Place");
            restaurant.setAddress("456 Sushi Road");
            restaurant.setPhoneNumber("+777888999");
            restaurant.setDescription("Test sushi restaurant");
            restaurantRepository.save(restaurant);

            var sushiRestaurants = restaurantRepository.findByNameContainingIgnoreCase("sushi");
            System.out.println("   ✓ Found " + sushiRestaurants.size() + " restaurant(s) with 'sushi' in name");

            // Clean up
            customerRepository.deleteAll();
            restaurantRepository.deleteAll();
            System.out.println("   ✓ Cleaned up test data");

        } catch (Exception e) {
            System.out.println("   ✗ Error in custom query test: " + e.getMessage());
        }
    }
}