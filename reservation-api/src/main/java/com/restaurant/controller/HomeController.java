package com.restaurant.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "{\"message\":\"Restaurant Reservation API\",\"version\":\"1.0.0\"}";
    }
}
