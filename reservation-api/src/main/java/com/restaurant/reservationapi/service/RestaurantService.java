package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.response.RestaurantResponseDTO;
import com.restaurant.reservationapi.dto.response.TableSummaryDTO;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::toRestaurantResponse)
                .toList();
    }

    private RestaurantResponseDTO toRestaurantResponse(Restaurant restaurant) {
        List<TableSummaryDTO> tableDTOs = restaurant.getTables().stream()
                .map(this::toTableSummary)
                .toList();
        return new RestaurantResponseDTO(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpenTime(),
                restaurant.getCloseTime(),
                tableDTOs);
    }

    private TableSummaryDTO toTableSummary(RestaurantTable table) {
        return new TableSummaryDTO(table.getId(), table.getTableNumber(), table.getCapacity());
    }
}
