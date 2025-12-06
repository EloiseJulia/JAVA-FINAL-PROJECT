package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.exception.NotFoundException;
import com.restaurant.restaurant_api.model.DiningTable;
import com.restaurant.restaurant_api.model.Restaurant;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import com.restaurant.restaurant_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             TableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    public List<Restaurant> findAll() {
        return restaurantRepository.findAll();
    }

    public Restaurant findById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant not found: " + restaurantId));
    }

    /**
     * 返回餐厅所有桌子（简单代理）
     */
    public List<DiningTable> findTablesByRestaurant(Long restaurantId) {
        Restaurant r = findById(restaurantId);
        // 如果表数据在关系中懒加载，确保访问时事务仍然有效（本方法为 readOnly transaction）
        return tableRepository.findByRestaurantId(restaurantId);
    }
}
