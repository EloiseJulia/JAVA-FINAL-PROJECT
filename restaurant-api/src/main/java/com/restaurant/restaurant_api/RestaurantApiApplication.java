package com.restaurant.restaurant_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@ComponentScan(basePackages = {
		"com.restaurant.restaurant_api",
		"com.restaurant.restaurant_api.config",
		"com.restaurant.restaurant_api.controller",
		"com.restaurant.restaurant_api.service",
		"com.restaurant.restaurant_api.repository",
		"com.restaurant.restaurant_api.dto",
		"com.restaurant.restaurant_api.model",
		"com.restaurant.restaurant_api.exception"
})
@RestController
public class RestaurantApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestaurantApiApplication.class, args);
	}

	@GetMapping("/app-test")
	public String appTest() {
		return "Application test works! " + java.time.LocalDateTime.now();
	}

	@GetMapping("/api/app-health")
	public String appHealth() {
		return "App health endpoint works! " + java.time.LocalDateTime.now();
	}
}