// service/TableService.java
package com.restaurant.service;

import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TableService {
    
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;
    
    public TableService(RestaurantTableRepository tableRepository, 
                       RestaurantService restaurantService) {
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
    }
    
    public TableResponse createTable(Long restaurantId, String tableNumber, int capacity) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        
        // Check if table number already exists in this restaurant
        if (tableRepository.existsByRestaurantIdAndTableNumber(restaurantId, tableNumber)) {
            throw new ValidationException(
                "Table number already exists in this restaurant");
        }
        
        RestaurantTable table = new RestaurantTable(tableNumber, capacity, restaurant);
        restaurant.addTable(table);
        
        RestaurantTable savedTable = tableRepository.save(table);
        return mapToTableResponse(savedTable);
    }
    
    public TableResponse getTableById(Long id) {
        RestaurantTable table = findTableById(id);
        return mapToTableResponse(table);
    }
    
    public List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        restaurantService.findRestaurantById(restaurantId); // Verify restaurant exists
        
        return tableRepository.findByRestaurantId(restaurantId).stream()
            .map(this::mapToTableResponse)
            .collect(Collectors.toList());
    }
    
    public TableResponse updateTable(Long id, String tableNumber, Integer capacity) {
        RestaurantTable table = findTableById(id);
        
        // Check if new table number conflicts with existing table
        if (tableNumber != null && !tableNumber.equals(table.getTableNumber())) {
            if (tableRepository.existsByRestaurantIdAndTableNumber(
                table.getRestaurant().getId(), tableNumber)) {
                throw new ValidationException(
                    "Table number already exists in this restaurant");
            }
            table.setTableNumber(tableNumber);
        }
        
        if (capacity != null) {
            table.setCapacity(capacity);
        }
        
        RestaurantTable updatedTable = tableRepository.save(table);
        return mapToTableResponse(updatedTable);
    }
    
    public void deleteTable(Long id) {
        RestaurantTable table = findTableById(id);
        
        // Check if table has future reservations
        boolean hasActiveReservations = table.getReservations().stream()
            .anyMatch(reservation -> 
                reservation.getStatus().toString().matches("PENDING|CONFIRMED"));
        
        if (hasActiveReservations) {
            throw new ValidationException(
                "Cannot delete table with active reservations");
        }
        
        tableRepository.delete(table);
    }
    
    public RestaurantTable findTableById(Long id) {
        return tableRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Table", id));
    }
    
    private TableResponse mapToTableResponse(RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setRestaurantId(table.getRestaurant().getId());
        response.setRestaurantName(table.getRestaurant().getName());
        return response;
    }
}