package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.entity.Restaurant;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getAll() {
        return restaurantService
                .getAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getById(@PathVariable Long id) {
        return toResponse(restaurantService.getById(id));
    }

    @PostMapping
    public RestaurantResponse create(
            @Valid @RequestBody CreateRestaurantRequest request
    ) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setCity(request.getCity());
        restaurant.setOpeningTime(LocalTime.parse(request.getOpeningTime()));
        restaurant.setClosingTime(LocalTime.parse(request.getClosingTime()));
        return toResponse(restaurantService.create(restaurant));
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setCity(restaurant.getCity());
        response.setOpeningTime(restaurant.getOpeningTime().toString());
        response.setClosingTime(restaurant.getClosingTime().toString());
        response.setAverageRating(restaurant.getAverageRating());
        return response;
    }
}


