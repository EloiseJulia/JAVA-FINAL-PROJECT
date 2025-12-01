package main.java.com.restaurant.service;

import com.restaurant.model.dto.request.CreateRestaurantRequest;
import com.restaurant.model.dto.response.RestaurantResponse;
import com.restaurant.model.dto.response.RestaurantSummaryResponse;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.repository.RestaurantRepository;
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
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    /**
     * 获取所有餐厅
     */
    @Transactional(readOnly = true)
    public List<RestaurantSummaryResponse> getAllRestaurants() {
        log.info("Fetching all restaurants");
        return restaurantRepository.findAll().stream()
                .map(RestaurantSummaryResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取餐厅详情
     */
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        log.info("Fetching restaurant by id: {}", id);
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found with id: " + id));

        RestaurantResponse response = RestaurantResponse.from(restaurant);
        // 设置餐桌信息
        response.setTables(restaurant.getTables().stream()
                .map(com.restaurant.model.dto.response.TableResponse::from)
                .collect(Collectors.toList()));

        return response;
    }

    /**
     * 创建新餐厅
     */
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        log.info("Creating new restaurant: {}", request.getName());

        // 检查餐厅名称是否已存在
        if (restaurantRepository.existsByName(request.getName())) {
            throw new RuntimeException("Restaurant with name '" + request.getName() + "' already exists");
        }

        // 验证营业时间
        if (request.getOpeningTime().isAfter(request.getClosingTime())) {
            throw new RuntimeException("Opening time must be before closing time");
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        log.info("Restaurant created successfully with id: {}", savedRestaurant.getId());

        return RestaurantResponse.from(savedRestaurant);
    }

    /**
     * 根据名称搜索餐厅
     */
    @Transactional(readOnly = true)
    public List<RestaurantSummaryResponse> searchRestaurants(String name) {
        log.info("Searching restaurants with name containing: {}", name);
        return restaurantRepository.findByNameContainingIgnoreCase(name).stream()
                .map(RestaurantSummaryResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 验证餐厅是否存在
     */
    @Transactional(readOnly = true)
    public void validateRestaurantExists(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RuntimeException("Restaurant not found with id: " + restaurantId);
        }
    }

    /**
     * 获取餐厅实体（内部使用）
     */
    @Transactional(readOnly = true)
    public Restaurant getRestaurantEntity(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found with id: " + id));
    }
}
