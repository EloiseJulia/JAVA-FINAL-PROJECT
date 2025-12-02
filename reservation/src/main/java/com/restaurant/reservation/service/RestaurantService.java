package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.RestaurantRequest;
import com.restaurant.reservation.dto.RestaurantResponse;
import com.restaurant.reservation.dto.TableRequest; // 新增导入
import com.restaurant.reservation.dto.TableResponse; // 新增导入
import com.restaurant.reservation.entity.Restaurant;
import com.restaurant.reservation.entity.Table; // 新增导入
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException;
import com.restaurant.reservation.repository.RestaurantRepository;
import com.restaurant.reservation.repository.TableRepository; // 新增导入
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository; // 注入 TableRepository

    public RestaurantService(RestaurantRepository restaurantRepository, TableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    // ======================================
    // 餐厅 CRUD
    // ======================================

    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        validateRestaurantHours(request.getOpenTime(), request.getCloseTime());

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        return mapToRestaurantResponse(savedRestaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        return mapToRestaurantResponse(restaurant);
    }

    // ======================================
    // 桌位管理 (Table Management)
    // ======================================

    @Transactional
    public TableResponse createTable(Long restaurantId, TableRequest request) {
        Restaurant restaurant = findRestaurantOrThrow(restaurantId);

        // 业务规则：容量检查
        if (request.getCapacity() <= 0) {
            throw new ValidationException("Table capacity must be positive.");
        }

        Table table = new Table();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant); // 关联餐厅

        Table savedTable = tableRepository.save(table);

        return mapToTableResponse(savedTable);
    }

    public Restaurant getById(Long id) {
        return findRestaurantOrThrow(id);
    }

    // ======================================
    // 辅助方法
    // ======================================

    private Restaurant findRestaurantOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
    }

    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhoneNumber(restaurant.getPhoneNumber());
        response.setOpenTime(restaurant.getOpenTime());
        response.setCloseTime(restaurant.getCloseTime());
        return response;
    }

    private TableResponse mapToTableResponse(Table table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setRestaurantId(table.getRestaurant().getId());
        return response;
    }

    private void validateRestaurantHours(LocalTime open, LocalTime close) {
        if (!open.isBefore(close)) {
            throw new ValidationException("Closing time must be after opening time.");
        }
    }
}