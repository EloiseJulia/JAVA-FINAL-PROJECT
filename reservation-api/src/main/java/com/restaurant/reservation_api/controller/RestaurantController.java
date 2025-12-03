package com.restaurant.reservation_api.controller;

import org.springframework.http.HttpStatus;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse create(@Valid @RequestBody CreateRestaurantRequest req) {
        var restaurant = service.createRestaurant(req);
        return RestaurantResponse.from(restaurant);
    }

    @GetMapping
    public java.util.List<RestaurantResponse> getAll() {
        return service.getAll().stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public RestaurantResponse get(@PathVariable Long id) {
        return RestaurantResponse.from(service.getRestaurant(id));
    }

    @PostMapping("/{id}/tables")
    @ResponseStatus(HttpStatus.CREATED)
    public com.restaurant.reservation_api.dto.response.TableResponse addTable(
            @PathVariable Long id,
            @RequestBody com.restaurant.reservation_api.dto.request.AddTableRequest req) {
        var table = service.addTable(id, req.tableNumber(), req.capacity());
        return com.restaurant.reservation_api.dto.response.TableResponse.from(table);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(@PathVariable Long id,
                                             @RequestParam LocalDate date) {
        return service.getAvailability(id, date);
    }
}