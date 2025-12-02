package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TableService {

    private final TableRepository tableRepository;
    private final RestaurantService restaurantService;

    public TableService(TableRepository tableRepository, RestaurantService restaurantService) {
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
    }

    public TableResponse createTable(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = restaurantService.getRestaurantEntity(restaurantId);

        Table table = new Table();
        table.setTableNumber(request.tableNumber());
        table.setCapacity(request.capacity());
        table.setRestaurant(restaurant);

        Table savedTable = tableRepository.save(table);
        return mapToResponse(savedTable);
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Table> findAvailableTablesForReservation(Long restaurantId, LocalDateTime reservationDateTime, int numberOfGuests) {
        return tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, numberOfGuests);
    }

    @Transactional(readOnly = true)
    public Table getTableEntity(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new com.restaurant.reservation_api.exception.ResourceNotFoundException("Table with id " + id + " not found"));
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


