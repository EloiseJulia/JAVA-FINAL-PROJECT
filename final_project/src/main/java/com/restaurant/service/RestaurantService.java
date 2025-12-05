package com.restaurant.service;

import java.util.List;
import java.util.stream.Collectors;  // 新增 import

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantSummaryResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository;

    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository, RestaurantTableRepository restaurantTableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantTableRepository = restaurantTableRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        // 创建并保存餐厅
        Restaurant savedRestaurant = restaurantRepository.save(new Restaurant(request.getName(), request.getAddress(),
                request.getOpeningTime(), request.getClosingTime()));

        // 处理桌列表（避免 NPE）
        if (request.getTables() != null && !request.getTables().isEmpty()) {
            for (CreateTableRequest tReq : request.getTables()) {  // 循环 CreateTableRequest
                RestaurantTable table = new RestaurantTable(tReq.getNumber(), tReq.getCapacity(), savedRestaurant);
                restaurantTableRepository.save(table);  // 逐个保存
            }
        }

        // 查询已保存的桌列表
        final Long restaurantId = savedRestaurant.getId();
        List<TableResponse> tables = restaurantTableRepository.findByRestaurantId(restaurantId).stream()
                .map(t -> new TableResponse(t.getId(), t.getNumber(), t.getCapacity()))
                .collect(Collectors.toList());

        return new RestaurantResponse(savedRestaurant.getId(), savedRestaurant.getName(), savedRestaurant.getAddress(),
                savedRestaurant.getOpeningTime(), savedRestaurant.getClosingTime(), tables);
    }

    public List<RestaurantSummaryResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(r -> new RestaurantSummaryResponse(r.getId(), r.getName(), r.getAddress()))
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id " + id));
        List<TableResponse> tables = restaurantTableRepository.findByRestaurantId(id).stream()
                .map(t -> new TableResponse(t.getId(), t.getNumber(), t.getCapacity()))
                .collect(Collectors.toList());
        return new RestaurantResponse(restaurant.getId(), restaurant.getName(), restaurant.getAddress(),
                restaurant.getOpeningTime(), restaurant.getClosingTime(), tables);
    }

    public List<TableResponse> getTables(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id " + restaurantId);
        }
        return restaurantTableRepository.findByRestaurantId(restaurantId).stream()
                .map(t -> new TableResponse(t.getId(), t.getNumber(), t.getCapacity()))
                .collect(Collectors.toList());
    }
}