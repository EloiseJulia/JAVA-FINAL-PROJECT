package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation.dto.response.AvailabilitySlotResponse;
import com.restaurant.reservation.dto.response.RestaurantResponse;
import com.restaurant.reservation.mapper.RestaurantMapper;
import com.restaurant.reservation.mapper.TableMapper;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RestaurantService {

    private static final Duration SLOT_DURATION = Duration.ofHours(2);
    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
        ReservationStatus.PENDING,
        ReservationStatus.CONFIRMED
    );

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             RestaurantTableRepository restaurantTableRepository,
                             ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantTableRepository = restaurantTableRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<RestaurantResponse> listRestaurants() {
        return restaurantRepository.findAll()
            .stream()
            .map(RestaurantMapper::toResponse)
            .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"));
        return RestaurantMapper.toResponse(restaurant);
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = RestaurantMapper.fromRequest(request);
        Restaurant saved = restaurantRepository.save(restaurant);
        if (request.getTables() != null) {
            List<RestaurantTable> tables = request.getTables().stream()
                .map(tableReq -> TableMapper.fromRequest(tableReq, saved))
                .collect(Collectors.toList());
            restaurantTableRepository.saveAll(tables);
            saved.getTables().addAll(tables);
        }
        return RestaurantMapper.toResponse(saved);
    }

    public List<AvailabilitySlotResponse> getAvailability(Long restaurantId,
                                                          LocalDate date,
                                                          LocalTime startTime) {
        if (date == null || startTime == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "date and time are required");
        }
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"));
        validateWithinBusinessHours(restaurant, startTime);
        LocalTime endTime = startTime.plus(SLOT_DURATION);
        if (endTime.isAfter(restaurant.getCloseTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Outside business hours");
        }
        List<RestaurantTable> tables = restaurantTableRepository.findByRestaurantId(restaurantId);
        return tables.stream()
            .filter(table -> isAvailable(table, date, startTime))
            .map(table -> TableMapper.toAvailability(table, true))
            .collect(Collectors.toList());
    }

    private void validateWithinBusinessHours(Restaurant restaurant, LocalTime startTime) {
        if (startTime.isBefore(restaurant.getOpenTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Before opening time");
        }
        if (!startTime.isBefore(restaurant.getCloseTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At or after closing time");
        }
    }

    private boolean isAvailable(RestaurantTable table, LocalDate date, LocalTime startTime) {
        List<Reservation> reservations = reservationRepository
            .findByRestaurantTableIdAndReservationDateAndStatusIn(table.getId(), date, ACTIVE_STATUSES);
        LocalTime endTime = startTime.plus(SLOT_DURATION);
        return reservations.stream().noneMatch(existing -> isOverlapping(
            existing.getStartTime(),
            existing.getStartTime().plus(SLOT_DURATION),
            startTime,
            endTime
        ));
    }

    private boolean isOverlapping(LocalTime aStart, LocalTime aEnd, LocalTime bStart, LocalTime bEnd) {
        return !(bEnd.isBefore(aStart) || bEnd.equals(aStart) || aEnd.isBefore(bStart) || aEnd.equals(bStart));
    }
}
