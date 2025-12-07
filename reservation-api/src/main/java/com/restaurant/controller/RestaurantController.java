package com.restaurant.controller;

import com.restaurant.dto.RestaurantCreateRequest;
import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.TableRequest;
import com.restaurant.dto.TableResponse;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody RestaurantCreateRequest request,
                                                     UriComponentsBuilder uriBuilder) {
        Restaurant restaurant = toEntity(request);
        Restaurant saved = restaurantService.create(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED)
                .location(uriBuilder.path("/api/restaurants/{id}")
                        .buildAndExpand(saved.getId()).toUri())
                .body(toResponse(saved));
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAll() {
        List<RestaurantResponse> responses = restaurantService.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(restaurantService.getById(id)));
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        List<TableResponse> tables = restaurant.getTables().stream()
                .map(table -> new TableResponse(table.getId(),
                        table.getTableNumber(), table.getCapacity()))
                .toList();
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tables
        );
    }

    private Restaurant toEntity(RestaurantCreateRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhoneNumber(request.phoneNumber());
        restaurant.setOpeningTime(request.openingTime());
        restaurant.setClosingTime(request.closingTime());
        request.tables().forEach(tableReq -> restaurant.addTable(toTable(tableReq)));
        return restaurant;
    }

    private TableEntity toTable(TableRequest request) {
        TableEntity table = new TableEntity();
        table.setTableNumber(request.tableNumber());
        table.setCapacity(request.capacity());
        return table;
    }
}
