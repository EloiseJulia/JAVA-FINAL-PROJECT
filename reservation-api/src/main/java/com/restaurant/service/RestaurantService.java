package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.NotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.RestaurantRepository;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        validateHours(request.openingTime(), request.closingTime());
        Restaurant restaurant = new Restaurant(
                request.name(),
                request.address(),
                request.phone(),
                request.openingTime(),
                request.closingTime()
        );
        request.tables().forEach(definition -> restaurant.getTables()
                .add(new TableEntity(definition.name(), definition.capacity(), restaurant)));
        Restaurant saved = restaurantRepository.save(restaurant);
        return toRestaurantResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::toRestaurantResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurant(Long id) {
        return toRestaurantResponse(getRestaurantEntity(id));
    }

    @Transactional(readOnly = true)
    public Restaurant getRestaurantEntity(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Restaurant %d not found".formatted(id)));
    }

    private void validateHours(LocalTime openingTime, LocalTime closingTime) {
        if (!closingTime.isAfter(openingTime)) {
            throw new BadRequestException("Closing time must be after opening time");
        }
    }

    private RestaurantResponse toRestaurantResponse(Restaurant restaurant) {
        List<TableResponse> tables = restaurant.getTables()
                .stream()
                .map(this::toTableResponse)
                .toList();
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tables
        );
    }

    private TableResponse toTableResponse(TableEntity table) {
        return new TableResponse(table.getId(), table.getName(), table.getCapacity());
    }
}
