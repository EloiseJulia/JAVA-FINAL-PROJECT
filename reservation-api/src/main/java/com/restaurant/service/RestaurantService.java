package com.restaurant.service;

import com.restaurant.dto.CreateRestaurantRequest;
import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.TableResponse;
import com.restaurant.dto.UpdateRestaurantRequest;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Service for managing restaurants.
 */
@Service
@Transactional
@SuppressWarnings({"DataFlowIssue", "null"})
public class RestaurantService {

    private static final double DEFAULT_RATING = 0.0;

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final ReviewService reviewService;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             RestaurantTableRepository tableRepository,
                             ReviewService reviewService) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reviewService = reviewService;
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        if (restaurantRepository.existsByName(request.getName())) {
            throw new ConflictException("Restaurant name already exists");
        }
        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getPhoneNumber(),
                request.getOpeningTime(),
                request.getClosingTime()
        );
        Restaurant saved = restaurantRepository.save(restaurant);
        return RestaurantResponse.fromEntity(saved, DEFAULT_RATING); // New restaurant has no ratings
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(restaurant -> {
                    Double averageRating = reviewService.getAverageRatingByRestaurant(restaurant.getId());
                    return RestaurantResponse.fromEntity(restaurant, averageRating);
                })
                .toList();
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public RestaurantResponse getRestaurant(Long id) {
        Restaurant restaurant = findById(id);
        Double averageRating = reviewService.getAverageRatingByRestaurant(id);
        return RestaurantResponse.fromEntity(restaurant, averageRating);
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public RestaurantResponse updateRestaurant(Long id, UpdateRestaurantRequest request) {
        Restaurant restaurant = findById(id);
        if (request.getName() != null && !request.getName().equals(restaurant.getName())
                && restaurantRepository.existsByName(request.getName())) {
            throw new ConflictException("Restaurant name already exists");
        }
        applyUpdates(restaurant, request);
        Restaurant saved = restaurantRepository.save(restaurant);
        Double averageRating = reviewService.getAverageRatingByRestaurant(id);
        return RestaurantResponse.fromEntity(Objects.requireNonNull(saved), averageRating);
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = findById(id);
        restaurantRepository.delete(restaurant);
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public List<TableResponse> checkAvailability(Long restaurantId, LocalDate date) {
        Objects.requireNonNull(restaurantId, "Restaurant id is required");
        Objects.requireNonNull(date, "Date is required");
        findById(restaurantId); // Validate restaurant exists
        return tableRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(TableResponse::fromEntity)
                .toList();
    }

    @SuppressWarnings("DataFlowIssue")
    private Restaurant findById(Long id) {
        Objects.requireNonNull(id, "Restaurant id is required");
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return Objects.requireNonNull(restaurant);
    }

    private void applyUpdates(Restaurant restaurant, UpdateRestaurantRequest request) {
        if (request.getName() != null) {
            restaurant.setName(request.getName());
        }
        if (request.getAddress() != null) {
            restaurant.setAddress(request.getAddress());
        }
        if (request.getPhoneNumber() != null) {
            restaurant.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getOpeningTime() != null) {
            restaurant.setOpeningTime(request.getOpeningTime());
        }
        if (request.getClosingTime() != null) {
            restaurant.setClosingTime(request.getClosingTime());
        }
    }
}


