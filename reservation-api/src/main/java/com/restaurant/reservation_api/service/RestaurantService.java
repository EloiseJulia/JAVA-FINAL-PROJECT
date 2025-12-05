package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.DiningTableResponse;
import com.restaurant.reservation_api.dto.RestaurantDetailResponse;
import com.restaurant.reservation_api.dto.RestaurantResponse;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.utils.ValidationUtil;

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

                ValidationUtil.validateBusinessHours(
                                restaurant.getOpeningTime(),
                                restaurant.getClosingTime(),
                                targetTime);

                Set<Long> occupied = findOccupiedTableIds(restaurantId, targetDate, targetTime);
                return diningTableRepository.findByRestaurantId(restaurantId)
                                .stream()
                                .filter(t -> !occupied.contains(t.getId()))
                                .map(this::convertToResponse)
                                .toList();
        }

        public List<DiningTableResponse> checkOccupancy(Long restaurantId,
                        LocalDate targetDate,
                        LocalTime targetTime) {
                Set<Long> occupied = findOccupiedTableIds(restaurantId, targetDate, targetTime);
                return diningTableRepository.findByRestaurantId(restaurantId)
                                .stream()
                                .filter(t -> occupied.contains(t.getId()))
                                .map(this::convertToResponse)
                                .toList();
        }

        /* ================================================================== */

        private Set<Long> findOccupiedTableIds(Long restaurantId,
                        LocalDate date,
                        LocalTime time) {
                return reservationRepository
                                .findByRestaurantIdAndReservedDateAndStatus(restaurantId, date, "CONFIRMED")
                                .stream()
                                .filter(r -> isTimeOverlapping(r, time))
                                .map(r -> r.getTable().getId())
                                .collect(Collectors.toSet());
        }

        private boolean isTimeOverlapping(Reservation r, LocalTime time) {
                LocalTime start = r.getReservedTime();
                LocalTime end = start.plusMinutes(r.getDurationMinutes());
                return !time.isBefore(start) && time.isBefore(end);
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
                                                .collect(Collectors.toList()));
        }

        private DiningTableResponse convertToResponse(DiningTable diningTable) {
                return new DiningTableResponse(
                                diningTable.getId(),
                                diningTable.getCapacity(),
                                diningTable.getTable_number());
        }
}
