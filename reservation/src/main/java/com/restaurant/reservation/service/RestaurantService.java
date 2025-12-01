package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.RestaurantRequest;
import com.restaurant.reservation.dto.RestaurantResponse;
import com.restaurant.reservation.entity.Restaurant;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalTime;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    // 构造器注入（手动）
    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    // -----------------------------------------------------------------
    // 1. CREATE 餐厅
    // -----------------------------------------------------------------
    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        // 1. DTO -> Entity
        Restaurant restaurant = convertToEntity(request);

        // 2. 业务规则校验
        validateBusinessHours(restaurant);

        // 3. 保存
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        // 4. Entity -> DTO 返回
        return new RestaurantResponse(savedRestaurant);
    }

    // -----------------------------------------------------------------
    // 2. READ 单个餐厅
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));

        return new RestaurantResponse(restaurant);
    }

    // -----------------------------------------------------------------
    // 3. READ 所有餐厅
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();

        // 使用 Stream API 保持方法简洁
        return restaurants.stream()
                .map(RestaurantResponse::new)
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------
    // 辅助方法
    // -----------------------------------------------------------------

    /** 辅助方法：DTO -> Entity 转换 */
    private Restaurant convertToEntity(RestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());
        return restaurant;
    }

    /** 辅助方法：验证营业时间 (业务规则) */
    private void validateBusinessHours(Restaurant restaurant) {
        LocalTime open = restaurant.getOpenTime();
        LocalTime close = restaurant.getCloseTime();

        // 业务规则 1: 开门时间必须早于关门时间
        if (open.isAfter(close) || open.equals(close)) {
            throw new IllegalArgumentException("Opening time must be strictly before closing time.");
        }
    }
}