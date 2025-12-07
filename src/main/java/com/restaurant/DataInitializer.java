package com.restaurant;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public void run(String... args) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Pasta Palace");
        restaurant.setAddress("123 Main Street");
        restaurant.setPhone("555-1234");
        restaurant.setOpenTime("11:00");
        restaurant.setCloseTime("22:00");
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        RestaurantTable table1 = new RestaurantTable();
        table1.setTableNumber("A1");
        table1.setCapacity(4);
        table1.setRestaurant(savedRestaurant);

        RestaurantTable table2 = new RestaurantTable();
        table2.setTableNumber("A2");
        table2.setCapacity(6);
        table2.setRestaurant(savedRestaurant);

        tableRepository.save(table1);
        tableRepository.save(table2);

        Customer customer = new Customer();
        customer.setName("John Smith");
        customer.setPhone("555-555-1234");
        customer.setEmail("john@example.com");
        Customer savedCustomer = customerRepository.save(customer);

        Reservation reservation = new Reservation();
        reservation.setReservationDate(LocalDate.now().plusDays(1));
        reservation.setReservationTime(LocalTime.of(18, 0));
        reservation.setNumberOfGuests(2);
        reservation.setCustomer(savedCustomer);
        reservation.setTable(table1);
        reservation.setStatus("COMPLETED");
        reservationRepository.save(reservation);

        System.out.println("Test data created:");
        System.out.println("- Restaurant: " + savedRestaurant.getName());
        System.out.println("- Customer: " + savedCustomer.getName());
        System.out.println("- Reservation ID: " + reservation.getId() + " (for testing reviews)");
    }
}