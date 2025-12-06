package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.NotFoundException;
import com.restaurant.restaurant_api.model.DiningTable;
import com.restaurant.restaurant_api.model.Restaurant;
import com.restaurant.restaurant_api.repository.TableRepository;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TableService {

    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public TableService(TableRepository tableRepository,
                        RestaurantRepository restaurantRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public List<DiningTable> findByRestaurant(Long restaurantId) {
        ensureRestaurantExists(restaurantId);
        return tableRepository.findByRestaurantId(restaurantId);
    }

    public DiningTable findById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Table not found: " + tableId));
    }

    /**
     * 创建餐厅内的新桌子（会检查桌号在餐厅内是否重复）
     */
    public DiningTable createTable(Long restaurantId, DiningTable requestTable) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant not found: " + restaurantId));

        if (tableRepository.existsByRestaurantIdAndTableNumber(restaurantId, requestTable.getTableNumber())) {
            throw new ConflictException("Table number already exists in restaurant: " + requestTable.getTableNumber());
        }

        requestTable.setRestaurant(restaurant);
        return tableRepository.save(requestTable);
    }

    private void ensureRestaurantExists(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new NotFoundException("Restaurant not found: " + restaurantId);
        }
    }
}
