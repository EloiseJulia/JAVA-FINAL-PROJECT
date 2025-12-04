// service/RestaurantService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private DtoConverter dtoConverter;

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(dtoConverter::toRestaurantResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return dtoConverter.toRestaurantResponse(restaurant);
    }

    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        validateRestaurantExists(restaurantId);
        return getTablesByRestaurantId(restaurantId);
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("餐厅不存在，ID: " + id));
    }

    private void validateRestaurantExists(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("餐厅不存在，ID: " + restaurantId);
        }
    }

    private List<TableResponse> getTablesByRestaurantId(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(dtoConverter::toTableResponse)
                .collect(Collectors.toList());
    }
}