package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.DiningTableResponse;
import com.restaurant.reservation_api.dto.RestaurantDetailResponse;
import com.restaurant.reservation_api.dto.RestaurantResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.utils.TimeRangeUtil;

import jakarta.persistence.EntityNotFoundException;

@Service
public class RestaurantService {
        private final RestaurantRepository restaurantRepository;
        private final ReservationRepository reservationRepository;
        private final DiningTableRepository diningTableRepository;

        public RestaurantService(RestaurantRepository restaurantRepository,
                        ReservationRepository reservationRepository,
                        DiningTableRepository diningTableRepository) {
                this.restaurantRepository = restaurantRepository;
                this.reservationRepository = reservationRepository;
                this.diningTableRepository = diningTableRepository;
        }

        public List<RestaurantResponse> getAllRestaurants() {
                return restaurantRepository.findAll()
                                .stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        public RestaurantDetailResponse getDetail(Long id) {
                Restaurant restaurant = restaurantRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found with id: " + id));
                return convertToDetailResponse(restaurant);
        }

        public List<DiningTableResponse> checkAvailability(Long restaurantId,
                        LocalDate targetDate,
                        LocalTime targetTime) {

                Restaurant restaurant = restaurantRepository.findById(restaurantId)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Restaurant not found with id: " + restaurantId));

                checkWithinBusinessHours(restaurant, targetTime);

                List<Long> occupied = findOccupiedTableIds(restaurantId, targetDate, targetTime);
                return findAvailableTables(restaurantId, occupied)
                                .stream()
                                .map(this::convertToResponse)
                                .toList();
        }

        private List<DiningTable> findAvailableTables(Long restaurantId, Collection<Long> occupied) {
                return diningTableRepository.findByRestaurantId(restaurantId)
                                .stream()
                                .filter(table -> !occupied.contains(table.getId()))
                                .toList();
        }

        private List<Long> findOccupiedTableIds(Long restaurantId, LocalDate date, LocalTime time) {
                return reservationRepository
                                .findByRestaurantIdAndReservedDateAndStatus(restaurantId, date,
                                                "CONFIRMED")
                                .stream()
                                .filter(r -> TimeRangeUtil.isBetween(time,
                                                r.getReservedTime(),
                                                r.getEndTime()))
                                .map(r -> r.getTable().getId())
                                .toList();
        }

        private void checkWithinBusinessHours(Restaurant restaurant, LocalTime targetTime) {
                if (!TimeRangeUtil.isBetween(targetTime,
                                restaurant.getOpeningTime(),
                                restaurant.getClosingTime())) {
                        throw new BusinessException(
                                        "Restaurant is open from %s to %s, but target time %s is outside these hours."
                                                        .formatted(restaurant.getOpeningTime(),
                                                                        restaurant.getClosingTime(), targetTime));
                }
        }

        private RestaurantResponse convertToResponse(Restaurant restaurant) {
                return new RestaurantResponse(
                                restaurant.getId(),
                                restaurant.getName(),
                                restaurant.getAddress(),
                                restaurant.getPhone());
        }

        private RestaurantDetailResponse convertToDetailResponse(Restaurant restaurant) {
                return new RestaurantDetailResponse(
                                restaurant.getId(),
                                restaurant.getName(),
                                restaurant.getAddress(),
                                restaurant.getPhone(),
                                restaurant.getTables()
                                                .stream()
                                                .map(this::convertToResponse)
                                                .toList());
        }

        private DiningTableResponse convertToResponse(DiningTable diningTable) {
                return new DiningTableResponse(
                                diningTable.getId(),
                                diningTable.getCapacity(),
                                diningTable.getTable_number());
        }
}
