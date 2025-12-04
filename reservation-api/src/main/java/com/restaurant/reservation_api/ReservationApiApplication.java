package com.restaurant.reservation_api;

import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;

@SpringBootApplication
public class ReservationApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservationApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initAllDatabase(RestaurantRepository restaurantRepo,
			CustomerRepository customerRepo) {
		return args -> {

			Restaurant r1 = new Restaurant(
					"Panda Express",
					"123 Main St",
					"555-0001",
					LocalTime.of(10, 0),
					LocalTime.of(18, 0));
			r1.addTable(4, 1).addTable(6, 2);
			restaurantRepo.save(r1);

			Restaurant r2 = new Restaurant(
					"Burger Palace",
					"456 Oak Ave",
					"555-0002",
					LocalTime.of(8, 0),
					LocalTime.of(23, 30));
			r2.addTable(2, 3).addTable(8, 4);
			restaurantRepo.save(r2);

			Restaurant r3 = new Restaurant(
					"Sushi Zen",
					"789 Pine Rd",
					"555-0003",
					LocalTime.of(11, 0),
					LocalTime.of(21, 0));
			r3.addTable(4, 5).addTable(4, 6);
			restaurantRepo.save(r3);

			// 顾客
			Customer c1 = new Customer("Alice Smith", "alice@mail.com", "111-1111");
			Customer c2 = new Customer("Bob Johnson", "bob@mail.com", "222-2222");
			customerRepo.saveAll(List.of(c1, c2));
		};
	}
}
