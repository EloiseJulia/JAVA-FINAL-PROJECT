package com.restaurant.reservationapi.config;

import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.DiningTableRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            CustomerRepository customerRepository) {
        return args -> {
            if (restaurantRepository.count() == 0) {
                Restaurant r = new Restaurant();
                r.setName("Sample Bistro");
                r.setAddress("123 Main St");
                r.setPhone("123-456-7890");
                r.setOpeningTime(LocalTime.of(12, 0));
                r.setClosingTime(LocalTime.of(22, 0));
                Restaurant saved = restaurantRepository.save(r);

                for (int i = 1; i <= 5; i++) {
                    DiningTable t = new DiningTable();
                    t.setTableNumber(i);
                    t.setCapacity(i < 3 ? 2 : 4);
                    t.setRestaurant(saved);
                    diningTableRepository.save(t);
                }
            }

            if (customerRepository.count() == 0) {
                Customer c = new Customer();
                c.setName("Alice");
                c.setEmail("alice@example.com");
                c.setPhone("555-0001");
                customerRepository.save(c);
            }
        };
    }
}
