package com.example.reservation_api.service;

import java.util.List;
import java.util.NoSuchElementException; // <<< 新增导入
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.request.TableRequest; // <<< 新增导入
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse;
import com.example.reservation_api.model.Restaurant;
import com.example.reservation_api.model.Table;
import com.example.reservation_api.repository.RestaurantRepository;
import com.example.reservation_api.repository.TableRepository; // <<< 新增导入

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository; // <<< 新增 Table Repository 注入

    @Override
    @Transactional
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
                    // 注意：你之前提供的 TableRequest DTO中没有 tableNumber 字段，我将其替换为 name 或直接移除。
                    // 假设你的 TableRequest DTO 已经被修复为只包含 capacity 和 name
                    table.setCapacity(tableReq.getCapacity());
                    table.setName(tableReq.getName()); 
                    table.setRestaurant(restaurant); 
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
        // 查找餐厅，如果找不到则抛出异常，由 GlobalExceptionHandler 捕获并返回 404
        return restaurantRepository.findById(id)
                .map(this::mapToRestaurantResponse)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + id));
    }

    @Override
    public List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        // 1. 根据 ID 查找 Restaurant 实体，如果找不到则抛出 404
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + restaurantId));

        // 2. 从 Restaurant 实体获取 tables 列表，并转换为 TableResponse DTO
        return restaurant.getTables().stream()
                .map(this::mapToTableResponse) // 使用统一的辅助方法
                .collect(Collectors.toList());
    }
    
    // <<< 核心修复：实现 createTable 抽象方法
    @Override
    @Transactional
    public TableResponse createTable(Long restaurantId, TableRequest request) {
        // 1. 查找依赖实体并验证存在性
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + restaurantId));
        
        // 2. 创建 Table 实体
        Table table = new Table();
        table.setCapacity(request.getCapacity());
        table.setName(request.getName()); // 假设 TableRequest 中有 name 字段
        
        // 3. 建立关联
        table.setRestaurant(restaurant);

        // 4. 保存 Table
        Table savedTable = tableRepository.save(table);

        // 5. 转换并返回 TableResponse
        return mapToTableResponse(savedTable);
    }
    
    // 统一 Table 实体到 DTO 的转换
    private TableResponse mapToTableResponse(Table table) {
        return TableResponse.builder()
                .id(table.getId())
                .name(table.getName())
                .capacity(table.getCapacity())
                .restaurantId(table.getRestaurant().getId())
                .build();
    }


    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        // 转换 tables 列表
        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(this::mapToTableResponse) // 使用统一的辅助方法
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