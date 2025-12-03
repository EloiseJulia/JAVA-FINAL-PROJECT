package com.restaurant.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/")
    public ResponseEntity<Map<String, String>> home() {
        Map<String, String> msg = new HashMap<>();
        msg.put("message", "Welcome to Restaurant Reservation API! 🍽️");
        msg.put("endpoints", "/api/customers, /api/restaurants, /api/reservations");
        msg.put("swagger", "http://localhost:8080/swagger-ui/index.html");
        msg.put("h2", "http://localhost:8080/h2-console");
        return ResponseEntity.ok(msg);
    }
}