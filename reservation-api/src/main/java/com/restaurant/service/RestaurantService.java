package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for restaurant management operations.
 */
@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                            RestaurantTableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    /**
     * Get all restaurants (summary view without tables).
     */
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(RestaurantResponse::fromEntitySummary)
                .collect(Collectors.toList());
    }

    /**
     * Get restaurant by ID with full details including tables.
     */
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return RestaurantResponse.fromEntity(restaurant);
    }

    /**
     * Create a new restaurant.
     */
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setDescription(request.getDescription());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        
        Restaurant saved = restaurantRepository.save(restaurant);
        return RestaurantResponse.fromEntity(saved);
    }

    /**
     * Add a table to a restaurant.
     */
    public TableResponse addTableToRestaurant(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        
        // Check if table number already exists in this restaurant
        if (tableRepository.existsByRestaurantIdAndTableNumber(restaurantId, request.getTableNumber())) {
            throw new ConflictException(
                    String.format("Table number '%s' already exists in this restaurant", request.getTableNumber()));
        }
        
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);
        
        RestaurantTable saved = tableRepository.save(table);
        return TableResponse.fromEntity(saved);
    }

    /**
     * Get all tables for a restaurant.
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        // Verify restaurant exists
        findRestaurantById(restaurantId);
        
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(TableResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific table by ID.
     */
    @Transactional(readOnly = true)
    public TableResponse getTableById(Long tableId) {
        RestaurantTable table = findTableById(tableId);
        return TableResponse.fromEntity(table);
    }

    /**
     * Find restaurant entity by ID or throw exception.
     */
    public Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));
    }

    /**
     * Find table entity by ID or throw exception.
     */
    public RestaurantTable findTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", "id", id));
    }
}
