package com.example.reservation_api.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.request.TableRequest;
import com.example.reservation_api.dto.response.RestaurantResponse;
import com.example.reservation_api.dto.response.TableResponse;
import com.example.reservation_api.exception.ResourceNotFoundException; // <<< 核心改动：新增导入
import com.example.reservation_api.model.Restaurant;
import com.example.reservation_api.model.Table;
import com.example.reservation_api.repository.RestaurantRepository;
import com.example.reservation_api.repository.TableRepository; 

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository; 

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
                    table.setCapacity(tableReq.getCapacity());
                    table.setName(tableReq.getName()); 
                    table.setRestaurant(restaurant); 
                    return table;
                })
                .toList(); 
        
        // 建立 One-to-Many 关联 (Restaurant -> Table)
        restaurant.setTables(tables); 

        // 3. 持久化到数据库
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
        // 优化：替换 NoSuchElementException 为 ResourceNotFoundException
        return restaurantRepository.findById(id)
                .map(this::mapToRestaurantResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id)); // <<< 修复
    }

    @Override
    public List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        // 1. 根据 ID 查找 Restaurant 实体，如果找不到则抛出 404
        // 优化：替换 NoSuchElementException 为 ResourceNotFoundException
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId)); // <<< 修复

        // 2. 从 Restaurant 实体获取 tables 列表，并转换为 TableResponse DTO
        return restaurant.getTables().stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public TableResponse createTable(Long restaurantId, TableRequest request) {
        // 1. 查找依赖实体并验证存在性
        // 优化：替换 NoSuchElementException 为 ResourceNotFoundException
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId)); // <<< 修复
        
        // 2. 创建 Table 实体
        Table table = new Table();
        table.setCapacity(request.getCapacity());
        table.setName(request.getName());
        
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
                .map(this::mapToTableResponse)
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