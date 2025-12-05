package com.restaurant.config;

import com.restaurant.model.entity.*;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData(
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            UserRepository userRepository,
            ReservationRepository reservationRepository) {

        return args -> {
            boolean shouldInitialize = shouldInitializeData(restaurantRepository);
            if (shouldInitialize) {
                initializeSampleData(
                        restaurantRepository,
                        diningTableRepository,
                        userRepository,
                        reservationRepository);
            }
        };
    }

    private boolean shouldInitializeData(RestaurantRepository restaurantRepository) {
        return restaurantRepository.count() == 0;
    }

    private void initializeSampleData(
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            UserRepository userRepository,
            ReservationRepository reservationRepository) {

        initializeUsers(userRepository);
        Restaurant restaurant1 = initializeRestaurant1(restaurantRepository);
        Restaurant restaurant2 = initializeRestaurant2(restaurantRepository);
        initializeTablesForRestaurant1(restaurant1, diningTableRepository);
        initializeTablesForRestaurant2(restaurant2, diningTableRepository);
        createSampleReservation(
                restaurantRepository,
                diningTableRepository,
                userRepository,
                reservationRepository);
        printInitializationSummary();
    }

    private void initializeUsers(UserRepository userRepository) {
        User regularUser = new User(
                "testuser",
                passwordEncoder.encode("password"),
                "John Smith",
                "user@example.com",
                "+1 555 123 4567",
                "USER");

        User adminUser = new User(
                "admin",
                passwordEncoder.encode("admin123"),
                "Admin User",
                "admin@example.com",
                "+1 555 987 6543",
                "ADMIN");

        userRepository.save(regularUser);
        userRepository.save(adminUser);
    }

    private Restaurant initializeRestaurant1(RestaurantRepository restaurantRepository) {
        Restaurant restaurant1 = new Restaurant(
                "Le Gourmet Paris",
                "123 Rue de la Paix",
                "Paris",
                "+33 1 23 45 67 89",
                "info@legourmetparis.fr",
                LocalTime.of(11, 0),
                LocalTime.of(23, 0),
                4,
                "Authentic French cuisine in the heart of Paris");

        return restaurantRepository.save(restaurant1);
    }

    private Restaurant initializeRestaurant2(RestaurantRepository restaurantRepository) {
        Restaurant restaurant2 = new Restaurant(
                "Tokyo Sushi Bar",
                "456 Ginza Street",
                "Tokyo",
                "+81 3 1234 5678",
                "reservations@tokyosushi.jp",
                LocalTime.of(12, 0),
                LocalTime.of(22, 0),
                3,
                "Fresh sushi and traditional Japanese dishes");

        return restaurantRepository.save(restaurant2);
    }

    private void initializeTablesForRestaurant1(Restaurant restaurant1,
            DiningTableRepository diningTableRepository) {
        createSmallTables(restaurant1, diningTableRepository, 1, 5, 2, "Window");
        createLargeTables(restaurant1, diningTableRepository, 6, 10, 4, "Main Hall");
    }

    private void initializeTablesForRestaurant2(Restaurant restaurant2,
            DiningTableRepository diningTableRepository) {
        createSmallTables(restaurant2, diningTableRepository, 1, 4, 2, "Sushi Bar");
        createLargeTables(restaurant2, diningTableRepository, 5, 8, 6, "Tatami Room");
    }

    private void createSmallTables(Restaurant restaurant,
            DiningTableRepository diningTableRepository,
            int start, int end, int capacity, String location) {
        for (int i = start; i <= end; i++) {
            DiningTable table = new DiningTable(i, capacity, location, restaurant);
            diningTableRepository.save(table);
        }
    }

    private void createLargeTables(Restaurant restaurant,
            DiningTableRepository diningTableRepository,
            int start, int end, int capacity, String location) {
        for (int i = start; i <= end; i++) {
            DiningTable table = new DiningTable(i, capacity, location, restaurant);
            diningTableRepository.save(table);
        }
    }

    private void createSampleReservation(
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            UserRepository userRepository,
            ReservationRepository reservationRepository) {

        User regularUser = getUserByUsername(userRepository, "testuser");
        Restaurant restaurant = getFirstRestaurant(restaurantRepository);
        DiningTable sampleTable = getFirstTable(restaurant, diningTableRepository);

        Reservation sampleReservation = createReservation(
                regularUser,
                sampleTable,
                LocalDate.now().plusDays(3),
                LocalTime.of(19, 0),
                LocalTime.of(21, 0),
                2,
                "Window seat preferred");

        reservationRepository.save(sampleReservation);
    }

    private User getUserByUsername(UserRepository userRepository, String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    private Restaurant getFirstRestaurant(RestaurantRepository restaurantRepository) {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        if (restaurants.isEmpty()) {
            throw new RuntimeException("No restaurants found");
        }
        return restaurants.get(0);
    }

    private DiningTable getFirstTable(Restaurant restaurant,
            DiningTableRepository diningTableRepository) {
        List<DiningTable> tables = diningTableRepository.findByRestaurantId(restaurant.getId());
        if (tables.isEmpty()) {
            throw new RuntimeException("No tables found for restaurant: " + restaurant.getName());
        }
        return tables.get(0);
    }

    private Reservation createReservation(User user, DiningTable table,
            LocalDate date, LocalTime startTime,
            LocalTime endTime, int guests,
            String specialRequests) {
        return new Reservation(
                date,
                startTime,
                endTime,
                guests,
                specialRequests,
                ReservationStatus.CONFIRMED,
                user,
                table);
    }

    private void printInitializationSummary() {
        System.out.println("✅ Sample data initialization completed successfully!");
        System.out.println("   Test users created:");
        System.out.println("   - Regular user: testuser / password");
        System.out.println("   - Admin user: admin / admin123");
        System.out.println("   Restaurants and tables created:");
        System.out.println("   - Le Gourmet Paris: 10 tables (5x2-person, 5x4-person)");
        System.out.println("   - Tokyo Sushi Bar: 8 tables (4x2-person, 4x6-person)");
        System.out.println("   Sample reservation created:");
        System.out.println("   - Date: " + LocalDate.now().plusDays(3));
        System.out.println("   - Time: 19:00-21:00");
        System.out.println("   - Restaurant: Le Gourmet Paris");
    }
}