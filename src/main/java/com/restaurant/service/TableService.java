package com.restaurant.service;

import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;

@Service
public class TableService {

    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public TableService(TableRepository tableRepository, RestaurantRepository restaurantRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public Table addTableToRestaurant(Long restaurantId, Table table) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        table.setRestaurant(restaurant);
        return tableRepository.save(table);
    }
}