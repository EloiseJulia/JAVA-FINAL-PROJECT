package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for Table business logic
 * Handles table operations and validations
 */
@Service
@Transactional
public class TableService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    /**
     * Create a new table for a restaurant
     * 
     * @param restaurantId the restaurant ID
     * @param table        the table to create
     * @return the created table
     * @throws ResourceNotFoundException if restaurant not found
     * @throws ConflictException         if table number already exists in the
     *                                   restaurant
     */
    public Table createTable(Long restaurantId, Table table) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));

        // Check if table number already exists in this restaurant
        Table existingTable = tableRepository.findByRestaurantIdAndTableNumber(restaurantId, table.getTableNumber());
        if (existingTable != null) {
            throw new ConflictException(
                    "Table number " + table.getTableNumber() + " already exists in this restaurant");
        }

        table.setRestaurant(restaurant);
        return tableRepository.save(table);
    }

    /**
     * Get all tables for a specific restaurant
     * 
     * @param restaurantId the restaurant ID
     * @return list of tables
     * @throws ResourceNotFoundException if restaurant not found
     */
    public List<Table> getTablesByRestaurantId(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        return tableRepository.findByRestaurantId(restaurantId);
    }

    /**
     * Get a table by ID
     * 
     * @param id the table ID
     * @return the table
     * @throws ResourceNotFoundException if table not found
     */
    public Table getTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
    }

    /**
     * Delete a table by ID
     * 
     * @param id the table ID
     * @throws ResourceNotFoundException if table not found
     */
    public void deleteTable(Long id) {
        if (!tableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Table", id);
        }
        tableRepository.deleteById(id);
    }
}
