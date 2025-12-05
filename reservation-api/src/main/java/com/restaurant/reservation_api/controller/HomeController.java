package com.restaurant.reservation_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Welcome to the Restaurant Reservation API! 🍽️ Use the API endpoints to interact with the system.";
    }
}