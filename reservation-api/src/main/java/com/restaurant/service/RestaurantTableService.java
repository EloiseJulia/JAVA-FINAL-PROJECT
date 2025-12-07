package com.restaurant.service;

import com.restaurant.dto.CreateTableRequest;
import com.restaurant.dto.TableResponse;
import com.restaurant.dto.UpdateTableRequest;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Service for managing restaurant tables.
 */
@Service
@Transactional
@SuppressWarnings({"DataFlowIssue", "null"})
public class RestaurantTableService {

    private static final int MIN_TABLE_CAPACITY = 1;

    private final RestaurantTableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public RestaurantTableService(RestaurantTableRepository tableRepository,
                                  RestaurantRepository restaurantRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public TableResponse createTable(Long restaurantId, CreateTableRequest request) {
        Objects.requireNonNull(restaurantId, "Restaurant id is required");
        var restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));

        if (tableRepository.existsByRestaurantIdAndTableNumber(restaurantId, request.getTableNumber())) {
            throw new ConflictException("Table number already exists in this restaurant");
        }

        validateCapacity(request.getCapacity());
        RestaurantTable table = new RestaurantTable(request.getTableNumber(), request.getCapacity());
        table.setRestaurant(restaurant);
        RestaurantTable saved = tableRepository.save(table);
        return TableResponse.fromEntity(Objects.requireNonNull(saved));
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public List<TableResponse> getTablesByRestaurant(Long restaurantId) {
        Objects.requireNonNull(restaurantId, "Restaurant id is required");
        
        // Check if restaurant exists first
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        
        return tableRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(TableResponse::fromEntity)
                .toList();
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public TableResponse getTable(Long id) {
        return TableResponse.fromEntity(findById(id));
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public TableResponse updateTable(Long id, UpdateTableRequest request) {
        RestaurantTable table = findById(id);
        if (request.getTableNumber() != null &&
                !request.getTableNumber().equals(table.getTableNumber()) &&
                tableRepository.existsByRestaurantIdAndTableNumber(table.getRestaurant().getId(),
                        request.getTableNumber())) {
            throw new ConflictException("Table number already exists in this restaurant");
        }
        applyUpdates(table, request);
        RestaurantTable saved = tableRepository.save(table);
        return TableResponse.fromEntity(Objects.requireNonNull(saved));
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public void deleteTable(Long id) {
        RestaurantTable table = findById(id);
        tableRepository.delete(table);
    }

    @SuppressWarnings("DataFlowIssue")
    private RestaurantTable findById(Long id) {
        Objects.requireNonNull(id, "Table id is required");
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
        return Objects.requireNonNull(table);
    }

    private void validateCapacity(Integer capacity) {
        if (capacity != null && capacity < MIN_TABLE_CAPACITY) {
            throw new ValidationException("Capacity must be at least " + MIN_TABLE_CAPACITY);
        }
    }

    private void applyUpdates(RestaurantTable table, UpdateTableRequest request) {
        if (request.getTableNumber() != null) {
            table.setTableNumber(request.getTableNumber());
        }
        if (request.getCapacity() != null) {
            validateCapacity(request.getCapacity());
            table.setCapacity(request.getCapacity());
        }
    }
}


