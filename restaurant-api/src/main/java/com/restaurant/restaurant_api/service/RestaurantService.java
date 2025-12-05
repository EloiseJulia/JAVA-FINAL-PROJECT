package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.RestaurantResponse;
import com.restaurant.restaurant_api.dto.ReviewResponse;
import com.restaurant.restaurant_api.dto.TableResponse;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.model.Restaurant;
import com.restaurant.restaurant_api.model.ReservationTable;
import com.restaurant.restaurant_api.model.Reservation;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import com.restaurant.restaurant_api.repository.TableRepository;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

        private final RestaurantRepository restaurantRepository;
        private final TableRepository tableRepository;
        private final ReservationRepository reservationRepository;

        public RestaurantService(
                        RestaurantRepository restaurantRepository,
                        TableRepository tableRepository,
                        ReservationRepository reservationRepository) {
                this.restaurantRepository = restaurantRepository;
                this.tableRepository = tableRepository;
                this.reservationRepository = reservationRepository;
        }

        public List<RestaurantResponse> getAllRestaurants() {
                return restaurantRepository.findAll().stream()
                                .map(this::toResponse)
                                .collect(Collectors.toList());
        }

        public RestaurantResponse getRestaurantById(Long id) {
                Restaurant restaurant = restaurantRepository.findWithTablesAndReviewsById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
                return toResponse(restaurant);
        }

        public ReservationTable getTableById(Long tableId) {
                if (tableId == null) {
                        throw new IllegalArgumentException("Table ID cannot be null");
                }
                return tableRepository.findById(tableId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Table not found with ID: " + tableId));
        }

        public List<TableResponse> getAvailableTablesOnDate(Long restaurantId, LocalDate date) {
                // 1. 验证餐厅存在
                Restaurant restaurant = restaurantRepository.findWithTablesById(restaurantId)
                                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

                // 2. 构造当天的时间范围（00:00 到 23:59:59.999999999）
                LocalDateTime startOfDay = date.atStartOfDay();
                LocalDateTime endOfDay = date.atTime(23, 59, 59).plusNanos(999_999_999);

                // 3. 对每张餐桌，检查当天是否有任何预约
                return restaurant.getTables().stream()
                                .filter(table -> {
                                        // ✅ 复用已工作的 existsByTableAndTimeOverlap
                                        return !reservationRepository.existsByTableAndTimeOverlap(
                                                        table.getId(), startOfDay, endOfDay);
                                })
                                .map(table -> new TableResponse(
                                                table.getId(),
                                                table.getTableNumber(),
                                                table.getCapacity()))
                                .collect(Collectors.toList());
        }

        public Restaurant getRestaurantEntityById(Long id) {
                if (id == null) {
                        throw new IllegalArgumentException("Restaurant ID cannot be null");
                }
                return restaurantRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Restaurant not found with ID: " + id));
        }

        private RestaurantResponse toResponse(Restaurant restaurant) {
                List<TableResponse> tableResponses = restaurant.getTables().stream()
                                .map(table -> new TableResponse(table.getId(), table.getTableNumber(),
                                                table.getCapacity()))
                                .collect(Collectors.toList());

                List<ReviewResponse> reviewResponses = restaurant.getReviews() != null
                                ? restaurant.getReviews().stream()
                                                .map(review -> new ReviewResponse(
                                                                review.getId(),
                                                                review.getCustomer().getName(),
                                                                review.getRestaurant().getName(),
                                                                review.getRating(),
                                                                review.getComment(),
                                                                review.getCreatedAt()))
                                                .collect(Collectors.toList())
                                : List.of();

                return new RestaurantResponse(
                                restaurant.getId(),
                                restaurant.getName(),
                                restaurant.getAddress(),
                                restaurant.getPhone(),
                                restaurant.getOpeningTime(),
                                restaurant.getClosingTime(),
                                tableResponses,
                                reviewResponses);
        }
}