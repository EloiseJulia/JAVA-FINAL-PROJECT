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
        table.setTableNumber(dto.getTableNumber());
        table.setRestaurant(restaurant);

        table = tableEntityRepository.save(table);
        return mapToResponseDto(table);
    }

    // Add: get all tables by restaurantId (with restaurant existence validation)
    public List<TableEntityResponseDto> getTablesByRestaurantId(Long restaurantId) {
        // First validate that the restaurant exists (to maintain API consistency:
        // return 404 instead of empty list)
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId);
        }

        List<TableEntity> tables = tableEntityRepository.findByRestaurantId(restaurantId);
        return tables.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // DTO mapping method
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