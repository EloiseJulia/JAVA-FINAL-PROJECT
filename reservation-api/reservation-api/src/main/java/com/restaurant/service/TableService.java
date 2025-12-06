package com.restaurant.service;

import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.request.UpdateTableRequest;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.exception.RestaurantNotFoundException;
import com.restaurant.exception.TableNotFoundException;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.repository.TableRepository;
import com.restaurant.repository.RestaurantRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TableService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public RestaurantTable createTable(CreateTableRequest request) {
        // Check if restaurant exists
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException());

        // Check if table number already exists in this restaurant
        if (tableRepository.findByRestaurantIdAndTableNumber(request.getRestaurantId(), request.getTableNumber())
                .isPresent()) {
            throw new InvalidReservationException("Table number already exists in this restaurant");
        }

        // Create new table
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);

        return tableRepository.save(table);
    }

    public Optional<RestaurantTable> getTableById(Long id) {
        return tableRepository.findById(id);
    }

    public List<RestaurantTable> getAllTables() {
        return tableRepository.findAll();
    }

    public List<RestaurantTable> getTablesByRestaurantId(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    public List<RestaurantTable> getTablesByMinCapacity(int minCapacity) {
        return tableRepository.findByCapacityGreaterThanEqual(minCapacity);
    }

    public RestaurantTable updateTable(Long id, UpdateTableRequest request) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new TableNotFoundException());

        // Check if restaurant exists
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException());

        // Update table properties
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);

        return tableRepository.save(table);
    }

    public void deleteTable(Long id) {
        if (!tableRepository.existsById(id)) {
            throw new TableNotFoundException();
        }
        tableRepository.deleteById(id);
    }
}