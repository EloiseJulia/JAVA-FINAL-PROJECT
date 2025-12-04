// src/main/java/com/restaurant/reservation_api/service/RestaurantService.java
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    // 返回 DTO 列表
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::toRestaurantResponse)
                .collect(Collectors.toList());
    }

    // 返回单个 DTO
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return toRestaurantResponse(restaurant);
    }

    // 返回桌子的 DTO 列表
    public List<TableResponse> getTablesByRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        return restaurant.getTables().stream()
                .map(table -> new TableResponse(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity()))
                .collect(Collectors.toList());
    }

    // 私有转换方法
    private RestaurantResponse toRestaurantResponse(Restaurant r) {
        List<TableResponse> tables = r.getTables().stream()
                .map(t -> new TableResponse(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());

        return new RestaurantResponse(
                r.getId(),
                r.getName(),
                r.getAddress(),
                r.getPhone(),
                r.getOpeningTime(),
                r.getClosingTime(),
                tables);
    }
}