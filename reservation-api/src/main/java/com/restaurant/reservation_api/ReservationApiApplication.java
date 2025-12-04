package com.restaurant.reservation_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Locale;

@SpringBootApplication
public class ReservationApiApplication {

	public static void main(String[] args) {
		// Make sure default api response language is English!
		Locale.setDefault(Locale.ENGLISH);
		SpringApplication.run(ReservationApiApplication.class, args);
	}
}
