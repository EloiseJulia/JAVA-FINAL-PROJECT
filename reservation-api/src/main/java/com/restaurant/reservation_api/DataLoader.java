package com.restaurant.reservation_api;

import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.password:password123}")
    private String adminPassword;

    public DataLoader(RestaurantRepository restaurantRepository,
            CustomerRepository customerRepository,
            ReservationRepository reservationRepository,
            PasswordEncoder passwordEncoder) {
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() == 0) {

            Restaurant r1 = new Restaurant();
            r1.setName("Italian Bistro");
            r1.setAddress("123 Pasta Lane");
            r1.setPhoneNumber("123-456-7890");
            r1.setOpeningTime(LocalTime.of(12, 0));
            r1.setClosingTime(LocalTime.of(22, 0));

            RestaurantTable t1 = new RestaurantTable();
            t1.setTableNumber(1);
            t1.setCapacity(2);
            t1.setRestaurant(r1);

            RestaurantTable t2 = new RestaurantTable();
            t2.setTableNumber(2);
            t2.setCapacity(4);
            t2.setRestaurant(r1);

            r1.setTables(List.of(t1, t2));
            restaurantRepository.save(r1);

            Customer c1 = new Customer();
            c1.setFirstName("John");
            c1.setLastName("Doe");
            c1.setEmail("john@test.com");
            c1.setPhoneNumber("555-0000");
            c1.setPassword(passwordEncoder.encode(adminPassword));
            c1.setRole(UserRole.ROLE_ADMIN.name());
            customerRepository.save(c1);

            Reservation pastCompletedReservation = new Reservation();
            pastCompletedReservation.setCustomer(c1);
            pastCompletedReservation.setTable(t1);
            pastCompletedReservation.setReservationTime(LocalDateTime.now().minusDays(1).withHour(18).withMinute(0));
            pastCompletedReservation.setGuestCount(2);
            pastCompletedReservation.setStatus(ReservationStatus.COMPLETED);
            reservationRepository.save(pastCompletedReservation);

            Reservation pastConfirmedReservation = new Reservation();
            pastConfirmedReservation.setCustomer(c1);
            pastConfirmedReservation.setTable(t2);
            pastConfirmedReservation.setReservationTime(LocalDateTime.now().minusDays(1).withHour(19).withMinute(0));
            pastConfirmedReservation.setGuestCount(4);
            pastConfirmedReservation.setStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(pastConfirmedReservation);
        }
    }
}