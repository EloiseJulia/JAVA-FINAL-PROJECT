package com.restaurant.reservation_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> home() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Welcome to Restaurant Reservation API");
        response.put("status", "UP");
        response.put("swagger-ui", "http://localhost:8080/swagger-ui.html");
        response.put("h2-console", "http://localhost:8080/h2-console");
        return response;
    }
}