package com.restaurant.reservation_api;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalTime;

@SpringBootApplication
public class ReservationApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReservationApiApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(RestaurantRepository restaurantRepository, TableRepository tableRepository) {
        return args -> {
            Restaurant restaurant1 = new Restaurant();
            restaurant1.setName("Sample Restaurant");
            restaurant1.setAddress("123 Main St");
            restaurant1.setOpeningTime(LocalTime.of(18, 0));
            restaurant1.setClosingTime(LocalTime.of(22, 0));
            restaurantRepository.save(restaurant1);

            TableEntity t1 = new TableEntity();
            t1.setRestaurant(restaurant1);
            t1.setCapacity(4);
            t1.setTableNumber("T1");
            tableRepository.save(t1);

            TableEntity t2 = new TableEntity();
            t2.setRestaurant(restaurant1);
            t2.setCapacity(4);
            t2.setTableNumber("T2");
            tableRepository.save(t2);

            Restaurant restaurant2 = new Restaurant();
            restaurant2.setName("Second Restaurant");
            restaurant2.setAddress("456 Oak Ave");
            restaurant2.setOpeningTime(LocalTime.of(17, 30));
            restaurant2.setClosingTime(LocalTime.of(21, 30));
            restaurantRepository.save(restaurant2);

            TableEntity b1 = new TableEntity();
            b1.setRestaurant(restaurant2);
            b1.setCapacity(6);
            b1.setTableNumber("B1");
            tableRepository.save(b1);

            TableEntity b2 = new TableEntity();
            b2.setRestaurant(restaurant2);
            b2.setCapacity(6);
            b2.setTableNumber("B2");
            tableRepository.save(b2);
        };
    }
}