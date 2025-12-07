package com.restaurant.controller;

import com.restaurant.dto.restaurant.RestaurantRequestDTO;
import com.restaurant.dto.restaurant.RestaurantResponseDTO;
import com.restaurant.mapper.RestaurantMapper;
import com.restaurant.model.Restaurant;
import com.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    /** Create a new restaurant */
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER') or hasRole('ADMIN')")
    public ResponseEntity<RestaurantResponseDTO> createRestaurant(@Valid @RequestBody RestaurantRequestDTO dto) {
        Restaurant restaurant = RestaurantMapper.toEntity(dto);
        Restaurant saved = restaurantService.createRestaurant(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED).body(RestaurantMapper.toDTO(saved));
    }

    /** Get all restaurants */
    @GetMapping
    public ResponseEntity<List<RestaurantResponseDTO>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        List<RestaurantResponseDTO> dtos = restaurants.stream()
                .map(RestaurantMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /** Get restaurant by ID */
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(RestaurantMapper.toDTO(restaurant));
    }

    /** Search restaurants by name */
    @GetMapping("/search/name")
    public ResponseEntity<List<RestaurantResponseDTO>> searchByName(@RequestParam String keyword) {
        List<Restaurant> restaurants = restaurantService.searchByName(keyword);
        List<RestaurantResponseDTO> dtos = restaurants.stream()
                .map(RestaurantMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /** Search restaurants by address */
    @GetMapping("/search/address")
    public ResponseEntity<List<RestaurantResponseDTO>> searchByAddress(@RequestParam String keyword) {
        List<Restaurant> restaurants = restaurantService.searchByAddress(keyword);
        List<RestaurantResponseDTO> dtos = restaurants.stream()
                .map(RestaurantMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /** Update restaurant */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER') or hasRole('ADMIN')")
    public ResponseEntity<RestaurantResponseDTO> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequestDTO dto) {
        Restaurant updated = RestaurantMapper.toEntity(dto);
        Restaurant saved = restaurantService.updateRestaurant(id, updated);
        return ResponseEntity.ok(RestaurantMapper.toDTO(saved));
    }

    /** Delete restaurant by ID */
    @DeleteMapping("/{restaurantId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long restaurantId) {
        restaurantService.deleteRestaurant(restaurantId);
        return ResponseEntity.noContent().build();
    }
}