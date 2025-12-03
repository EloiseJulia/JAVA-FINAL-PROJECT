package com.restaurant.service;

import com.restaurant.model.TableEntity;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service for table operations.
 */
@Service
public class TableService {
    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    /** Get table by ID */
    public TableEntity getTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));
    }

    /** Get all tables in the system */
    public List<TableEntity> getAllTables() {
        return tableRepository.findAll();
    }

    /** Get tables belonging to a restaurant */
    public List<TableEntity> getTablesByRestaurant(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    /** Get tables that can hold required number of guests */
    public List<TableEntity> getTablesByCapacity(Long restaurantId, int capacity) {
        return tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, capacity);
    }

    /** Create a new table */
    public TableEntity createTable(TableEntity table) {
        return tableRepository.save(table);
    }

    /** Update table info */
    public TableEntity updateTable(Long id, TableEntity updated) {
        TableEntity table = getTableById(id);
        table.setCapacity(updated.getCapacity());
        table.setTableNumber(updated.getTableNumber());
        table.setRestaurant(updated.getRestaurant());
        return tableRepository.save(table);
    }

    /** Delete a table */
    public void deleteTable(Long id) {
        tableRepository.deleteById(id);
    }
}
