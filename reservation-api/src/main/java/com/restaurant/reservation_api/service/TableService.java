package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TableService {
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public TableService(TableRepository tableRepository, RestaurantRepository restaurantRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public TableResponse createTable(CreateTableRequest request) {
        Restaurant restaurant = findRestaurantById(request.restaurantId());
        checkTableNumberUnique(restaurant.getId(), request.tableNumber());

        Table table = new Table(
            request.tableNumber(),
            request.capacity(),
            restaurant
        );
        restaurant.addTable(table);
        Table saved = tableRepository.save(table);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        findRestaurantById(restaurantId);
        return tableRepository.findByRestaurantId(restaurantId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TableResponse getTableById(Long id) {
        Table table = findTableById(id);
        return mapToResponse(table);
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private Table findTableById(Long id) {
        return tableRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private void checkTableNumberUnique(Long restaurantId, Integer tableNumber) {
        if (tableRepository.findByRestaurantIdAndTableNumber(restaurantId, tableNumber).isPresent()) {
            throw new ConflictException("Table number " + tableNumber + " already exists in this restaurant");
        }
    }

    private TableResponse mapToResponse(Table table) {
        return new TableResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity(),
            table.getRestaurant().getId()
        );
    }
}

