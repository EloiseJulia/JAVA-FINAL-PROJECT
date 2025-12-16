package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.response.RestaurantResponseDTO;
import com.restaurant.reservationapi.dto.response.TableSummaryDTO;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.ReviewRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;

    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> getAllRestaurants(String cityFilter) {
        List<Restaurant> restaurants = cityFilter == null || cityFilter.isBlank()
                ? restaurantRepository.findAll()
                : restaurantRepository.findAllByCityIgnoreCaseOrderByNameAsc(cityFilter.trim());

        return restaurants.stream()
                .map(this::toRestaurantResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponseDTO getRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return toRestaurantResponse(restaurant);
    }

    private RestaurantResponseDTO toRestaurantResponse(Restaurant restaurant) {
        List<TableSummaryDTO> tableDTOs = restaurant.getTables().stream()
                .map(this::toTableSummary)
                .toList();
        
        Double averageRating = reviewRepository.calculateAverageRatingByRestaurantId(restaurant.getId());
        
        return new RestaurantResponseDTO(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getCity(),
                restaurant.getPhone(),
                restaurant.getOpenTime(),
                restaurant.getCloseTime(),
                tableDTOs,
                averageRating != null ? averageRating : 0.0);
    }

    private TableSummaryDTO toTableSummary(RestaurantTable table) {
        return new TableSummaryDTO(table.getId(), table.getTableNumber(), table.getCapacity());
    }
}
