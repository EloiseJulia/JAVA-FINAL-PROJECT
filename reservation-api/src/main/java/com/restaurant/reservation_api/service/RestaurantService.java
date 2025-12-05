package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantWithReviewsResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReviewRepository reviewRepository;

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        validateRestaurantRequest(request);

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhone(request.phone());
        restaurant.setEmail(request.email());
        restaurant.setOpeningTime(request.openingTime());
        restaurant.setClosingTime(request.closingTime());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(savedRestaurant);
    }

    private void validateRestaurantRequest(CreateRestaurantRequest request) {
        if (request.openingTime().isAfter(request.closingTime())) {
            throw new BusinessException("Opening time must be before closing time");
        }

        if (restaurantRepository.existsByName(request.name())) {
            throw new ConflictException("Restaurant with this name already exists");
        }

        if (request.openingTime().isBefore(java.time.LocalTime.of(6, 0))) {
            throw new BusinessException("Opening time cannot be before 6:00 AM");
        }

        if (request.closingTime().isAfter(java.time.LocalTime.of(23, 59))) {
            throw new BusinessException("Closing time cannot be after midnight");
        }
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return mapToRestaurantResponse(restaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public RestaurantWithReviewsResponse getRestaurantWithReviews(Long restaurantId) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        Double averageRating = reviewRepository.calculateAverageRating(restaurantId);
        Long reviewCount = reviewRepository.countByRestaurantId(restaurantId);

        List<com.restaurant.reservation_api.dto.response.ReviewResponse> reviews = reviewRepository
                .findByRestaurantIdOrderByCreatedAtDesc(restaurantId).stream()
                .map(review -> new com.restaurant.reservation_api.dto.response.ReviewResponse(
                        review.getId(),
                        review.getRating(),
                        review.getComment(),
                        review.getCreatedAt().toString(),
                        review.getUpdatedAt() != null ? review.getUpdatedAt().toString() : null,
                        new com.restaurant.reservation_api.dto.response.CustomerResponse(
                                review.getCustomer().getId(),
                                review.getCustomer().getFullName(),
                                review.getCustomer().getEmail(),
                                review.getCustomer().getPhone()),
                        new com.restaurant.reservation_api.dto.response.RestaurantSummary(
                                review.getRestaurant().getId(),
                                review.getRestaurant().getName())))
                .collect(Collectors.toList());

        return new RestaurantWithReviewsResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                averageRating,
                reviewCount != null ? reviewCount.intValue() : 0,
                reviews);
    }

    public TableResponse addTableToRestaurant(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = findRestaurantById(restaurantId);

        if (tableRepository.existsByTableNumber(request.tableNumber())) {
            throw new ConflictException("Table with this number already exists");
        }

        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.tableNumber());
        table.setCapacity(request.capacity());
        table.setRestaurant(restaurant);

        restaurant.addTable(table);

        RestaurantTable savedTable = tableRepository.save(table);
        return mapToTableResponse(savedTable);
    }

    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);
        return tables.stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());
    }

    public void deleteTable(Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (!table.getReservations().isEmpty()) {
            throw new BusinessException("Cannot delete table with existing reservations");
        }

        tableRepository.delete(table);
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        Double averageRating = reviewRepository.calculateAverageRating(restaurant.getId());
        Long reviewCount = reviewRepository.countByRestaurantId(restaurant.getId());

        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getEmail(),
                restaurant.getOpeningTime().toString(),
                restaurant.getClosingTime().toString(),
                averageRating,
                reviewCount != null ? reviewCount.intValue() : 0,
                tableResponses);
    }

    private TableResponse mapToTableResponse(RestaurantTable table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getRestaurant().getId());
    }
}