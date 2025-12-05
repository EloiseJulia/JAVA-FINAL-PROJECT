package com.example.reservation_api.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse;
import com.example.reservation_api.model.Restaurant;
import com.example.reservation_api.repository.RestaurantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor // Lombok 会自动为 final 字段生成构造器进行依赖注入
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Override
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        // 1. DTO -> Entity 转换
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        // 注意: Table 实体需要通过单独的 API 或内部方法添加，这里只处理 Restaurant 自身属性。

        // 2. 持久化到数据库
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        // 3. Entity -> Response DTO 转换
        return mapToRestaurantResponse(savedRestaurant);
    }

    @Override
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RestaurantResponse getRestaurantById(Long id) {
        // 注意: 这里使用 orElse(null)，但在 Commit 13/14 中我们应该用自定义异常处理 404
        Restaurant restaurant = restaurantRepository.findById(id).orElse(null); 

        if (restaurant == null) {
            // 暂时返回 null，后续通过异常处理返回 404
            return null;
        }
        return mapToRestaurantResponse(restaurant);
    }

    // 辅助方法：将 Restaurant Entity 转换为 RestaurantResponse DTO
    // 遵循 Clean Code 原则，将转换逻辑封装起来
    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        // 转换 tables 列表
        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(table -> TableResponse.builder()
                        .id(table.getId())
                        .tableNumber(table.getTableNumber())
                        .capacity(table.getCapacity())
                        .build())
                .collect(Collectors.toList());

        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phone(restaurant.getPhone())
                .openingTime(restaurant.getOpeningTime())
                .closingTime(restaurant.getClosingTime())
                .tables(tableResponses)
                .build();
    }
}