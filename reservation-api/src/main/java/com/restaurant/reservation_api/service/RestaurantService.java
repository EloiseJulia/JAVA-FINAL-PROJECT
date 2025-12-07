package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.RestaurantRequestDto;
import com.restaurant.reservation_api.dto.response.RestaurantResponseDto;
import com.restaurant.reservation_api.dto.response.TableEntityResponseDto;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableService tableService;

    public RestaurantResponseDto createRestaurant(RestaurantRequestDto dto) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(dto.getName());
        restaurant.setAddress(dto.getAddress());
        restaurant.setOpeningTime(dto.getOpeningTime());
        restaurant.setClosingTime(dto.getClosingTime());
        restaurant = restaurantRepository.save(restaurant);
        return mapToResponseDto(restaurant, null);
    }

    public RestaurantResponseDto getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));

        List<TableEntityResponseDto> tables = tableService.getTablesByRestaurantId(id);
        return mapToResponseDto(restaurant, tables);
    }

    public List<RestaurantResponseDto> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return restaurants.stream()
                .map(r -> mapToResponseDto(r, null))
                .collect(Collectors.toList());
    }

    private RestaurantResponseDto mapToResponseDto(Restaurant restaurant, List<TableEntityResponseDto> tables) {
        RestaurantResponseDto response = new RestaurantResponseDto();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        response.setTables(tables);
        return response;
    }
}