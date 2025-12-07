package com.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import com.restaurant.model.Restaurant;
import com.restaurant.service.RestaurantService;
import com.restaurant.dto.request.RestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;

@RestController
@RequestMapping("/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @PostMapping
    public RestaurantResponse createRestaurant(@RequestBody RestaurantRequest request) {
        Restaurant r = restaurantService.createRestaurant(
            request.getName(),
            request.getAddress(),
            request.getPhone(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
        return toResponse(r);
    }

    @GetMapping("/{id}")
    public RestaurantResponse getRestaurant(@PathVariable Long id) {
        return toResponse(restaurantService.getRestaurantById(id));
    }

    @GetMapping
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants()
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private RestaurantResponse toResponse(Restaurant r) {
        RestaurantResponse resp = new RestaurantResponse();
        resp.setId(r.getId());
        resp.setName(r.getName());
        resp.setAddress(r.getAddress());
        resp.setPhone(r.getPhone());
        resp.setOpeningTime(r.getOpeningTime());
        resp.setClosingTime(r.getClosingTime());
        return resp;
    }
}
