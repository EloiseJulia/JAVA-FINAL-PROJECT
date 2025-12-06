package com.restaurant.reservation_api.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.RestaurantModel;
import com.restaurant.reservation_api.service.RestaurantService;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/RestaurantModel")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @Autowired
    private RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // View all restaurants
    @GetMapping
    public ResponseEntity<List<RestaurantModel>> getAllRestaurant() {
        List<RestaurantModel> restaurants = restaurantService.getAllRestaurant();
        return new ResponseEntity<>(restaurants, HttpStatus.OK);
    }

    // View restaurant details(including tables)
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantModel> getRestaurantDetail(@PathVariable Long id) {
        RestaurantModel restaurant = restaurantService.getRestaurantDetailsById(id);
        return new ResponseEntity<>(restaurant, HttpStatus.OK);
    }

    // Check restaurant availability for a specific date
    @GetMapping("/{id}/bookable")
    public ResponseEntity<Boolean> checkStatus(
            @PathVariable Long id,
            @RequestParam LocalDate date) {
        boolean isBookable = restaurantService.checkRestaurantStatus(id, date);
        return new ResponseEntity<>(isBookable, HttpStatus.OK);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }
}