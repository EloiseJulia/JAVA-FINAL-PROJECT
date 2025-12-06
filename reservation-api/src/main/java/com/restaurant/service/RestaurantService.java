package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.NotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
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

    @Transactional(readOnly = true)
    public List<TableResponse> getAvailability(Long restaurantId,
                                               LocalDateTime startTime,
                                               LocalDateTime endTime,
                                               int partySize) {
        Restaurant restaurant = getRestaurantEntity(restaurantId);
        
        // Validate request parameters against basic rules
        validateTimeRange(startTime, endTime);
        ensureFuture(startTime);
        ensureSameDay(startTime, endTime);
        ensureWithinOpeningHours(restaurant, startTime, endTime);
        if (partySize <= 0) {
            throw new BadRequestException("Party size must be positive");
        }

        // Filter tables: must hold the party size AND have no conflicting reservations
        return restaurant.getTables().stream()
                .filter(table -> table.getCapacity() >= partySize)
                .filter(table -> reservationRepository.findConflicts(table, startTime, endTime).isEmpty())
                .map(this::toTableResponse)
                .toList();
    }

    private void validateHours(LocalTime openingTime, LocalTime closingTime) {
        if (!closingTime.isAfter(openingTime)) {
            throw new BadRequestException("Closing time must be after opening time");
        }
    }

    private void validateTimeRange(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new BadRequestException("End time must be after start time");
        }
    }

    private void ensureFuture(LocalDateTime start) {
        if (!start.isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Reservations must be scheduled in the future");
        }
    }

    private void ensureSameDay(LocalDateTime start, LocalDateTime end) {
        LocalDate startDate = start.toLocalDate();
        if (!startDate.equals(end.toLocalDate())) {
            throw new BadRequestException("Reservation must start and end on the same day");
        }
    }

    private void ensureWithinOpeningHours(Restaurant restaurant, LocalDateTime start, LocalDateTime end) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        LocalTime startLocalTime = start.toLocalTime();
        LocalTime endLocalTime = end.toLocalTime();
        if (startLocalTime.isBefore(opening) || endLocalTime.isAfter(closing)) {
            throw new BadRequestException("Reservation must be within restaurant opening hours");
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
