package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, RestaurantTableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    @SuppressWarnings("null")
    public Restaurant create(CreateRestaurantRequest req) {
        Objects.requireNonNull(req, "CreateRestaurantRequest is required");
        Objects.requireNonNull(req.name, "Restaurant name is required");
        Objects.requireNonNull(req.openTime, "openTime is required");
        Objects.requireNonNull(req.closeTime, "closeTime is required");
        if (req.openTime.isAfter(req.closeTime) || req.openTime.equals(req.closeTime)) {
            throw new IllegalArgumentException("openTime must be before closeTime");
        }
        var r = new Restaurant(req.name, req.address, req.phone, req.openTime, req.closeTime);
        var saved = restaurantRepository.save(r);
        if (req.tables != null && !req.tables.isEmpty()) {
            var tables = req.tables.stream()
                    .map(t -> new RestaurantTable(t.tableNumber, t.capacity, saved))
                    .collect(Collectors.toList());
            tableRepository.saveAll(tables);
            // attach to restaurant
            tables.forEach(saved::addTable);
        }
        return saved;
    }

    public java.util.List<Restaurant> findAll() { return restaurantRepository.findAll(); }

    @SuppressWarnings("null")
    public Restaurant findById(Long id){
        return restaurantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }
}
