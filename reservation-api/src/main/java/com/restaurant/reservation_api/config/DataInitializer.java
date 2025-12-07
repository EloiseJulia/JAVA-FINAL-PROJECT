package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

        private final RestaurantRepository restaurantRepository;
        private final CustomerRepository customerRepository;
        private final ReservationRepository reservationRepository;
        private final PasswordEncoder passwordEncoder;

        public DataInitializer(RestaurantRepository restaurantRepository,
                        CustomerRepository customerRepository,
                        ReservationRepository reservationRepository,
                        PasswordEncoder passwordEncoder) {
                this.restaurantRepository = restaurantRepository;
                this.customerRepository = customerRepository;
                this.reservationRepository = reservationRepository;
                this.passwordEncoder = passwordEncoder;
        }

        @Override
        public void run(String... args) throws Exception {
                if (restaurantRepository.count() == 0) {
                        initData();
                }
        }

        private void initData() {
                Restaurant r1 = new Restaurant("Italian Bistro", "123 Pasta Lane", "555-0101", LocalTime.of(12, 0),
                                LocalTime.of(22, 0));
                Restaurant r2 = new Restaurant("Sushi Master", "456 Fish Blvd", "555-0102", LocalTime.of(11, 0),
                                LocalTime.of(23, 0));

                List<RestaurantTable> r1Tables = List.of(
                                new RestaurantTable("T1", 2, r1),
                                new RestaurantTable("T2", 4, r1),
                                new RestaurantTable("T3", 6, r1));
                r1.setTables(r1Tables);

                List<RestaurantTable> r2Tables = List.of(
                                new RestaurantTable("A1", 2, r2),
                                new RestaurantTable("A2", 4, r2));
                r2.setTables(r2Tables);

                restaurantRepository.save(r1);
                restaurantRepository.save(r2);

                Customer c1 = new Customer("John", "Doe", "john.doe@example.com", passwordEncoder.encode("password123"),
                                "ROLE_USER",
                                "13800138000");
                Customer c2 = new Customer("Alice", "Smith", "alice.smith@example.com",
                                passwordEncoder.encode("password123"),
                                "ROLE_USER", "13800138001");

                customerRepository.saveAll(List.of(c1, c2));

                Reservation res1 = new Reservation(
                                LocalDate.now().minusDays(1),
                                LocalTime.of(18, 30),
                                4,
                                ReservationStatus.CONFIRMED,
                                c1,
                                r1Tables.get(1));

                Reservation res2 = new Reservation(
                                LocalDate.now().plusDays(2),
                                LocalTime.of(12, 0),
                                2,
                                ReservationStatus.PENDING,
                                c2,
                                r2Tables.get(0));

                reservationRepository.saveAll(List.of(res1, res2));

                System.out.println("Data initialized successfully!");
        }
}