package com.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.BadRequestException;
import com.restaurant.model.Table;
import com.restaurant.model.Restaurant;
import com.restaurant.repository.TableRepository;
import com.restaurant.repository.RestaurantRepository;

import java.util.List;

@Service
public class TableService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public Table getTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    public List<Table> getTablesByRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found");
        }
        return tableRepository.findByRestaurantId(restaurantId);
    }

    public Table createTable(Integer tableNumber, Integer capacity, Long restaurantId) {
        if (capacity == null || capacity <= 0) {
            throw new BadRequestException("Table capacity must be greater than 0");
        }
    
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    
        Table table = new Table();
        table.setTableNumber(tableNumber);
        table.setCapacity(capacity);
        table.setRestaurant(restaurant);
    
        return tableRepository.save(table);
    }


    public List<Table> getAllTables() {
        return tableRepository.findAll();
    }
    public Table updateTable(Long tableId, Integer tableNumber, Integer capacity) {
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (capacity != null && capacity <= 0) {
            throw new BadRequestException("Table capacity must be greater than 0");
        }

        if (tableNumber != null) table.setTableNumber(tableNumber);
        if (capacity != null) table.setCapacity(capacity);

        return tableRepository.save(table);
    }

    public void deleteTable(Long tableId) {
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        tableRepository.delete(table);
    }
}
