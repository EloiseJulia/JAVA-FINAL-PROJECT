package com.restaurant.service.impl;

import com.restaurant.model.Restaurant;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.service.RestaurantService;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableSummaryResponse;

import com.restaurant.model.RestaurantTable;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantServiceImpl(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    private TableSummaryResponse mapTableToSummaryDto(RestaurantTable table) {
        TableSummaryResponse dto = new TableSummaryResponse();
        dto.setId(table.getId());
        dto.setTableNumber(table.getTableNumber());
        dto.setCapacity(table.getCapacity());
        return dto;
    }

    @Override
    public RestaurantResponse getRestaurantDetails(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());

        List<TableSummaryResponse> tables = restaurant.getTables().stream()
                .map(this::mapTableToSummaryDto)
                .collect(Collectors.toList());
        response.setTables(tables);

        return response;
    }

    @Override
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(restaurant -> {
                    RestaurantResponse response = new RestaurantResponse();
                    response.setId(restaurant.getId());
                    response.setName(restaurant.getName());
                    response.setAddress(restaurant.getAddress());
                    return response;
                })
                .collect(Collectors.toList());
    }
}