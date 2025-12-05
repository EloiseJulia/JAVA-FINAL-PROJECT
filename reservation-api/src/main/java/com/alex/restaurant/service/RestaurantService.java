package com.alex.restaurant.service;

import com.alex.restaurant.dto.response.RestaurantResponse;
import com.alex.restaurant.entity.Restaurant;
import com.alex.restaurant.entity.Table;
import com.alex.restaurant.exception.ResourceNotFoundException;
import com.alex.restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    @Autowired
    private RestaurantRepository restaurantRepository;  // FIXED: Import ensures findAll/findById

    public List<RestaurantResponse> getAll() {
        return restaurantRepository.findAll()  // FIXED: findAll() from JpaRepository
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)  // FIXED: findById from JpaRepository
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found ID: " + id));
        return mapToResponse(restaurant);
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        return RestaurantResponse.builder()  // FIXED: .builder() with @Builder in DTO
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phone(restaurant.getPhone())
                .tables(restaurant.getTables().stream()
                        .map(t -> t.getTableNumber() + " (" + t.getCapacity() + " seats)")
                        .collect(Collectors.toList()))
                .build();
    }
}