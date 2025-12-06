package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.repository.RestaurantTableRepository;
import com.restaurant.restaurant_api.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TableServiceImpl implements TableService {

    private final RestaurantTableRepository tableRepository;

    @Autowired
    public TableServiceImpl(RestaurantTableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Override
    public RestaurantTable createTable(RestaurantTable restaurantTable, Restaurant restaurant) {
        // Set the restaurant for the table
        restaurantTable.setRestaurant(restaurant);
        // Save and return the table
        return tableRepository.save(restaurantTable);
    }

    @Override
    public List<RestaurantTable> getTablesByRestaurant(Restaurant restaurant) {
        // Return all tables for the given restaurant
        return tableRepository.findByRestaurant(restaurant);
    }

    @Override
    public Optional<RestaurantTable> getTableById(Long tableId) {
        // Retrieve the table by its ID
        return tableRepository.findById(tableId);
    }

    @Override
    public RestaurantTable updateTable(Long tableId, RestaurantTable updatedTable) {
        // Find the table by ID
        RestaurantTable existingTable = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        // Update table details
        existingTable.setCapacity(updatedTable.getCapacity());
        existingTable.setName(updatedTable.getName());

        // Save and return the updated table
        return tableRepository.save(existingTable);
    }

    @Override
    public void deleteTable(Long tableId) {
        // Check if the table exists
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        // Delete the table
        tableRepository.delete(table);
    }
}
