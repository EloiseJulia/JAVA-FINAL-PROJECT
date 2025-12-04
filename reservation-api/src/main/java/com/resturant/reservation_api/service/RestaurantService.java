package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateRestaurantRequest;
import com.resturant.reservation_api.dto.request.UpdateRestaurantRequest;
import com.resturant.reservation_api.dto.response.RestaurantResponse;
import com.resturant.reservation_api.dto.response.RestaurantSummary;
import com.resturant.reservation_api.exception.ConflictException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 餐厅管理服务
 */
@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             TableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    /**
     * 创建餐厅
     */
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        // 检查名称是否重复
        if (restaurantRepository.findByName(request.getName()).isPresent()) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists");
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setDescription(request.getDescription());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());

        Restaurant saved = restaurantRepository.save(restaurant);
        return toResponse(saved);
    }

    /**
     * 根据ID获取餐厅
     */
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return toResponse(restaurant);
    }

    /**
     * 获取所有餐厅
     */
    @Transactional(readOnly = true)
    public List<RestaurantSummary> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return restaurants.stream().map(this::toSummary).collect(Collectors.toList());
    }

    /**
     * 根据名称搜索餐厅
     */
    @Transactional(readOnly = true)
    public List<RestaurantSummary> searchRestaurants(String name) {
        List<Restaurant> restaurants = restaurantRepository.findByAddressContaining(name);
        return restaurants.stream().map(this::toSummary).collect(Collectors.toList());
    }

    /**
     * 更新餐厅信息
     */
    public RestaurantResponse updateRestaurant(Long id, UpdateRestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));

        // 检查名称是否与其他餐厅冲突
        if (request.getName() != null && !request.getName().equals(restaurant.getName())) {
            if (restaurantRepository.findByName(request.getName()).isPresent()) {
                throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists");
            }
            restaurant.setName(request.getName());
        }

        if (request.getAddress() != null) {
            restaurant.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            restaurant.setPhone(request.getPhone());
        }
        if (request.getDescription() != null) {
            restaurant.setDescription(request.getDescription());
        }
        if (request.getOpenTime() != null) {
            restaurant.setOpenTime(request.getOpenTime());
        }
        if (request.getCloseTime() != null) {
            restaurant.setCloseTime(request.getCloseTime());
        }

        Restaurant updated = restaurantRepository.save(restaurant);
        return toResponse(updated);
    }

    /**
     * 删除餐厅
     */
    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Restaurant", id);
        }

        // 检查是否有关联的餐桌
        List<Table> tables = tableRepository.findByRestaurantId(id);
        if (!tables.isEmpty()) {
            throw new ConflictException(
                    "Cannot delete restaurant with existing tables. Please delete all tables first.");
        }

        restaurantRepository.deleteById(id);
    }

    /**
     * 转换为详情响应
     */
    private RestaurantResponse toResponse(Restaurant restaurant) {
        List<Table> tables = tableRepository.findByRestaurantId(restaurant.getId());
        int totalCapacity = tables.stream().mapToInt(Table::getCapacity).sum();
        
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getDescription(),
                totalCapacity,
                restaurant.getOpenTime(),
                restaurant.getCloseTime(),
                tables.size()
        );
    }

    /**
     * 转换为摘要响应
     */
    private RestaurantSummary toSummary(Restaurant restaurant) {
        List<Table> tables = tableRepository.findByRestaurantId(restaurant.getId());
        int totalCapacity = tables.stream().mapToInt(Table::getCapacity).sum();
        long availableTableCount = tables.stream()
                .filter(t -> t.getStatus() == TableStatus.AVAILABLE)
                .count();
        
        return new RestaurantSummary(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                totalCapacity,
                (int) availableTableCount
        );
    }
}
