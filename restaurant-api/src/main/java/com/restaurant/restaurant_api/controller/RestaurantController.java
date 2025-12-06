// RestaurantController.java
package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.response.RestaurantResponse;
import com.restaurant.restaurant_api.model.Restaurant;
import com.restaurant.restaurant_api.service.RestaurantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public RestaurantResponse getRestaurant(@PathVariable Long id) {
        return toResponseDTO(restaurantService.findById(id));
    }

    // DTO 转换方法
    private RestaurantResponse toResponseDTO(Restaurant r) {
        RestaurantResponse dto = new RestaurantResponse();
        dto.setId(r.getId());
        dto.setName(r.getName());
        dto.setAddress(r.getAddress());
        dto.setPhone(r.getPhone());
        dto.setOpeningTime(r.getOpeningTime());
        dto.setClosingTime(r.getClosingTime());
        return dto;
    }
}
