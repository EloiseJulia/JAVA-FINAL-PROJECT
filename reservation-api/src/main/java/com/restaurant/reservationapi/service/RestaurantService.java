package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.request.UpdateRestaurantRequest;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private DtoConverter dtoConverter;

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());

        Restaurant saved = restaurantRepository.save(restaurant);
        return dtoConverter.toRestaurantResponse(saved);
    }

    public RestaurantResponse updateRestaurant(Long id, UpdateRestaurantRequest request) {
        Restaurant restaurant = findRestaurantById(id);

        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());

        Restaurant updated = restaurantRepository.save(restaurant);
        return dtoConverter.toRestaurantResponse(updated);
    }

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
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(dtoConverter::toTableResponse)
                .collect(Collectors.toList());
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Restaurant not found, ID: " + id));
    }

    private void validateRestaurantExists(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found, ID: " + restaurantId);
        }
    }
}
