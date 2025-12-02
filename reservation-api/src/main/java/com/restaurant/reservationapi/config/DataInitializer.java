package com.restaurant.reservationapi.config;

import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create sample restaurants with tables
        Restaurant goldenFork = createGoldenFork();
        Restaurant bellaItalia = createBellaItalia();

        List<RestaurantTable> goldenForkTables = createTablesForGoldenFork(goldenFork);
        List<RestaurantTable> bellaItaliaTables = createTablesForBellaItalia(bellaItalia);

        // Create sample users first (for authentication / authorization)
        User adminUser = createAdminUser();
        User regularUser = createRegularUser();

        // Create sample customers and link them to users
        Customer john = createCustomer(
                "John",
                "Doe",
                "john.doe@example.com",
                "+86 138 0000 0001",
                regularUser);  // Link to regular user

        Customer jane = createCustomer(
                "Jane",
                "Smith",
                "jane.smith@example.com",
                "+86 138 0000 0002",
                adminUser);  // Not linked to any user

        // Create sample reservations using future time slots
        createSampleReservations(goldenForkTables, bellaItaliaTables, john, jane);
    }

    // -------- Restaurant & Tables --------

    private Restaurant createGoldenFork() {
        Restaurant restaurant = new Restaurant();
        restaurant.setName("The Golden Fork");
        restaurant.setAddress("123 Main Street, Shanghai");
        restaurant.setPhoneNumber("+86 21 1234 5678");
        restaurant.setOpeningTime(LocalTime.of(11, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        return restaurantRepository.save(restaurant);
    }

    private Restaurant createBellaItalia() {
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Bella Italia");
        restaurant.setAddress("456 Nanjing Road, Shanghai");
        restaurant.setPhoneNumber("+86 21 8888 8888");
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(23, 0));
        return restaurantRepository.save(restaurant);
    }

    private List<RestaurantTable> createTablesForGoldenFork(Restaurant restaurant) {
        return List.of(
                saveTable(restaurant, 1, 2),
                saveTable(restaurant, 2, 4),
                saveTable(restaurant, 3, 4),
                saveTable(restaurant, 4, 6),
                saveTable(restaurant, 5, 8)
        );
    }

    private List<RestaurantTable> createTablesForBellaItalia(Restaurant restaurant) {
        return List.of(
                saveTable(restaurant, 1, 2),
                saveTable(restaurant, 2, 4),
                saveTable(restaurant, 3, 6)
        );
    }

    private RestaurantTable saveTable(Restaurant restaurant, int tableNumber, int capacity) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(tableNumber);
        table.setCapacity(capacity);
        table.setRestaurant(restaurant);
        return tableRepository.save(table);
    }

    // -------- Customers --------

    private Customer createCustomer(
            String firstName,
            String lastName,
            String email,
            String phoneNumber,
            User user) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhoneNumber(phoneNumber);
        customer.setUser(user);  // Link to user
        return customerRepository.save(customer);
    }

    // -------- Users (for JWT auth) --------

    private User createAdminUser() {
        User admin = userRepository.findByUsername("admin")
                .orElseGet(User::new);
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        return userRepository.save(admin);
    }

    private User createRegularUser() {
        User user = userRepository.findByUsername("user")
                .orElseGet(User::new);
        user.setUsername("user");
        user.setEmail("user@example.com");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setRole(Role.USER);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    // -------- Sample Reservations --------

    private void createSampleReservations(
            List<RestaurantTable> goldenForkTables,
            List<RestaurantTable> bellaItaliaTables,
            Customer john,
            Customer jane) {

        LocalDateTime tomorrow18 = LocalDateTime.now()
                .plusDays(1)
                .withHour(18)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        LocalDateTime tomorrow20 = tomorrow18.plusHours(2);
        LocalDateTime dayAfter19 = LocalDateTime.now()
                .plusDays(2)
                .withHour(19)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        // Golden Fork reservations
        saveReservation(goldenForkTables.get(0), john, tomorrow18, 2, ReservationStatus.CONFIRMED);
        saveReservation(goldenForkTables.get(1), jane, tomorrow20, 4, ReservationStatus.PENDING);

        // Bella Italia reservations
        saveReservation(bellaItaliaTables.get(0), john, dayAfter19, 2, ReservationStatus.CONFIRMED);
        saveReservation(bellaItaliaTables.get(1), jane, dayAfter19.plusHours(2), 4, ReservationStatus.PENDING);
    }

    private void saveReservation(
            RestaurantTable table,
            Customer customer,
            LocalDateTime reservationTime,
            int numberOfGuests,
            ReservationStatus status) {
        Reservation reservation = new Reservation();
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(reservationTime);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(status);
        reservationRepository.save(reservation);
    }
}
