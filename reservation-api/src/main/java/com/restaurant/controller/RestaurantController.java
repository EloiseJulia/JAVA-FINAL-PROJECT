package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.mapper.SimpleMapper;
import com.restaurant.model.Restaurant;
import com.restaurant.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService service;

    public RestaurantController(RestaurantService service) { this.service = service; }

    @GetMapping
    public List<RestaurantResponse> all() {
        return service.findAll().stream().map(SimpleMapper::toRestaurantResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public RestaurantResponse get(@PathVariable Long id) {
        Restaurant r = service.findById(id);
        return SimpleMapper.toRestaurantResponse(r);
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Validated @RequestBody CreateRestaurantRequest req) {
        var r = service.create(req);
        return ResponseEntity.status(201).body(SimpleMapper.toRestaurantResponse(r));
    }
}
