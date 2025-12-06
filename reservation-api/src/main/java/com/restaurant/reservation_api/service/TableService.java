package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.TableEntityRequestDto;
import com.restaurant.reservation_api.dto.response.TableEntityResponseDto;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.TableEntity;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TableService {

    @Autowired
    private TableEntityRepository tableEntityRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public TableEntityResponseDto createTable(TableEntityRequestDto dto) {
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Restaurant not found with ID: " + dto.getRestaurantId()));

        TableEntity table = new TableEntity();
        table.setCapacity(dto.getCapacity());
        table.setTableNumber(dto.getTableNumber()); // ✅ Integer 类型，与 DTO 一致
        table.setRestaurant(restaurant);

        table = tableEntityRepository.save(table);
        return mapToResponseDto(table);
    }

    // ✅ 新增：根据 restaurantId 获取所有餐桌（验证餐厅存在）
    public List<TableEntityResponseDto> getTablesByRestaurantId(Long restaurantId) {
        // 先验证餐厅是否存在（保持 API 一致性：404 而不是空列表）
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId);
        }

        List<TableEntity> tables = tableEntityRepository.findByRestaurantId(restaurantId);
        return tables.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // ✅ DTO 映射方法
    private TableEntityResponseDto mapToResponseDto(TableEntity table) {
        TableEntityResponseDto response = new TableEntityResponseDto();
        response.setId(table.getId());
        response.setCapacity(table.getCapacity());
        response.setTableNumber(table.getTableNumber());
        if (table.getRestaurant() != null) {
            response.setRestaurantId(table.getRestaurant().getId());
        }
        return response;
    }
}