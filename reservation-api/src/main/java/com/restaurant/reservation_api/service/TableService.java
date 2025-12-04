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

@Service
public class TableService {

    @Autowired
    private TableEntityRepository tableEntityRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public TableEntityResponseDto createTable(TableEntityRequestDto dto) {
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + dto.getRestaurantId()));

        TableEntity table = new TableEntity();
        table.setCapacity(dto.getCapacity());
        table.setTableNumber(dto.getTableNumber());
        table.setRestaurant(restaurant);
        table = tableEntityRepository.save(table);

        return mapToResponseDto(table);
    }

    private TableEntityResponseDto mapToResponseDto(TableEntity table) {
        TableEntityResponseDto response = new TableEntityResponseDto();
        response.setId(table.getId());
        response.setCapacity(table.getCapacity());
        response.setTableNumber(table.getTableNumber());
        response.setRestaurantId(table.getRestaurant().getId());
        return response;
    }

    // TODO: 添加getTablesByRestaurant(Long restaurantId)等方法
}