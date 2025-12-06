// src/main/java/com/example/reservation_api/service/RestaurantServiceImpl.java

package com.example.reservation_api.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <<< 确保导入了 Transactional

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse;
import com.example.reservation_api.model.Restaurant;
import com.example.reservation_api.model.Table;
import com.example.reservation_api.repository.RestaurantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional // <<< 推荐在写入操作上添加事务注解
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        
        // 1. DTO -> Entity 转换 (Restaurant 自身属性)
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());

        // 2. 核心修改: 处理 Tables 列表，并建立双向关联
        List<Table> tables = request.getTables().stream()
                .map(tableReq -> {
                    Table table = new Table();
                    table.setTableNumber(tableReq.getTableNumber());
                    table.setCapacity(tableReq.getCapacity());
                    table.setRestaurant(restaurant); // 建立 Many-to-One 关联 (Table -> Restaurant)
                    return table;
                })
                .toList(); 
        
        // 建立 One-to-Many 关联 (Restaurant -> Table)
        restaurant.setTables(tables); 

        // 3. 持久化到数据库 (由于 Restaurant 实体上配置了 CascadeType.ALL，Tables 也会被保存)
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        // 4. Entity -> Response DTO 转换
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
        // 查找餐厅，如果找不到则返回 null
        return restaurantRepository.findById(id)
                .map(this::mapToRestaurantResponse)
                .orElse(null); 
    }

    // <<< 新增方法：实现接口中的 getTablesByRestaurantId
    @Override
    public List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        // 1. 根据 ID 查找 Restaurant 实体
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);

        if (restaurant == null) {
            // 如果餐厅不存在，返回一个空的列表（Controller 层会根据返回结果决定如何响应）
            return List.of(); 
        }

        // 2. 从 Restaurant 实体获取 tables 列表，并转换为 TableResponse DTO
        return restaurant.getTables().stream()
                .map(table -> TableResponse.builder()
                        .id(table.getId())
                        .tableNumber(table.getTableNumber())
                        .capacity(table.getCapacity())
                        .build())
                .collect(Collectors.toList());
    }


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