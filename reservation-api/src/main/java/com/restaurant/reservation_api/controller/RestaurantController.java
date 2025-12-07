package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<Restaurant> getAll() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public Restaurant getDetails(@PathVariable Long id) {
        return restaurantService.getRestaurant(id);
    }
}