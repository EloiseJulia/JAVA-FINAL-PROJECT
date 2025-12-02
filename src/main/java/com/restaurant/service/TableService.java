package com.restaurant.service;

import com.restaurant.model.dto.request.CreateTableRequest;
import com.restaurant.model.dto.response.TableResponse;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import com.restaurant.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TableService {

    private final TableRepository tableRepository;
    private final RestaurantService restaurantService;

    /**
     * 获取餐厅的所有餐桌
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getTablesByRestaurant(Long restaurantId) {
        log.info("Fetching tables for restaurant id: {}", restaurantId);
        restaurantService.validateRestaurantExists(restaurantId);

        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(TableResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 创建新餐桌
     */
    public TableResponse createTable(CreateTableRequest request) {
        log.info("Creating new table: {} for restaurant id: {}",
                request.getTableNumber(), request.getRestaurantId());

        Restaurant restaurant = restaurantService.getRestaurantEntity(request.getRestaurantId());

        // 检查桌号是否已存在
        if (tableRepository.existsByRestaurantIdAndTableNumber(
                request.getRestaurantId(), request.getTableNumber())) {
            throw new RuntimeException("Table with number '" + request.getTableNumber() +
                    "' already exists in this restaurant");
        }

        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);

        RestaurantTable savedTable = tableRepository.save(table);
        log.info("Table created successfully with id: {}", savedTable.getId());

        return TableResponse.from(savedTable);
    }

    /**
     * 根据ID获取餐桌
     */
    @Transactional(readOnly = true)
    public TableResponse getTableById(Long id) {
        log.info("Fetching table by id: {}", id);
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id));

        return TableResponse.from(table);
    }

    /**
     * 获取能容纳指定人数的最小餐桌
     */
    @Transactional(readOnly = true)
    public List<TableResponse> findAvailableTables(Long restaurantId, Integer numberOfGuests) {
        log.info("Finding available tables for {} guests in restaurant id: {}",
                numberOfGuests, restaurantId);

        restaurantService.validateRestaurantExists(restaurantId);

        return tableRepository.findSmallestAvailableTable(restaurantId, numberOfGuests).stream()
                .map(TableResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 获取餐桌实体（内部使用）
     */
    @Transactional(readOnly = true)
    public RestaurantTable getTableEntity(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id));
    }

    /**
     * 验证餐桌容量
     */
    public void validateTableCapacity(RestaurantTable table, Integer numberOfGuests) {
        if (!table.canAccommodate(numberOfGuests)) {
            throw new RuntimeException("Table capacity " + table.getCapacity() +
                    " is insufficient for " + numberOfGuests + " guests");
        }
    }
}