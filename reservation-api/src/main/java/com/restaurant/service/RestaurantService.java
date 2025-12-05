package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.DiningTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.DiningTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {

    private static final int DEFAULT_RESERVATION_DURATION_HOURS = 2;

    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository; // 修复：使用DiningTableRepository

    public RestaurantService(RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository) { // 修复：使用DiningTableRepository
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository; // 修复：使用DiningTableRepository
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                request.getOpeningTime(),
                request.getClosingTime());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return new RestaurantResponse(savedRestaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(RestaurantResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return new RestaurantResponse(restaurant);
    }

    @Transactional(readOnly = true)
    public List<DiningTable> getRestaurantTables(Long restaurantId) { // 修复：返回List<DiningTable>
        findRestaurantById(restaurantId);
        return diningTableRepository.findByRestaurantId(restaurantId); // 修复：使用diningTableRepository
    }

    @Transactional(readOnly = true)
    public List<DiningTable> getAvailableTables(Long restaurantId, Integer guests, // 修复：返回List<DiningTable>
            java.time.LocalDateTime dateTime) {
        Restaurant restaurant = findRestaurantById(restaurantId);

        validateReservationTime(restaurant, dateTime);

        java.time.LocalDateTime endTime = dateTime.plusHours(DEFAULT_RESERVATION_DURATION_HOURS);

        return diningTableRepository.findAvailableTablesByCapacity( // 修复：使用正确的方法名
                restaurantId, guests, dateTime, endTime);
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private void validateReservationTime(Restaurant restaurant, java.time.LocalDateTime dateTime) {
        java.time.LocalTime reservationTime = dateTime.toLocalTime();
        java.time.LocalDate reservationDate = dateTime.toLocalDate();

        if (reservationDate.isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Cannot make reservations for past dates");
        }

        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new IllegalArgumentException(
                    String.format("Reservation time must be between %s and %s",
                            restaurant.getOpeningTime(),
                            restaurant.getClosingTime()));
        }
    }
}
