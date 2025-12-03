package com.restaurant.reservationapi.service.impl;

import com.restaurant.reservationapi.dto.request.CreateTableRequest;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.RestaurantTableRepository;
import com.restaurant.reservationapi.service.TableService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TableServiceImpl implements TableService {

    private final RestaurantTableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public TableServiceImpl(RestaurantTableRepository tableRepository,
                            RestaurantRepository restaurantRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public List<TableResponse> getTablesForRestaurant(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TableResponse createTable(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new BusinessException("Restaurant not found"));

        RestaurantTable table = new RestaurantTable();
        table.setName(request.getName());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);

        RestaurantTable saved = tableRepository.save(table);
        return toResponse(saved);
    }

    private TableResponse toResponse(RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setName(table.getName());
        response.setCapacity(table.getCapacity());
        return response;
    }
}
