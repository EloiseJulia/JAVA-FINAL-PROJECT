package com.restaurant.reservationapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.restaurant", "com.restaurant.reservationapi"})
@EntityScan(basePackages = "com.restaurant.model")
@EnableJpaRepositories(basePackages = "com.restaurant.repository")
public class ReservationApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservationApiApplication.class, args);
	}

}
