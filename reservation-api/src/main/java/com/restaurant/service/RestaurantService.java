package com.restaurant.service;

import com.restaurant.dto.AvailabilityResponse;
import com.restaurant.dto.RestaurantCreateRequest;
import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.RestaurantTableRequest;
import com.restaurant.dto.RestaurantTableResponse;
import com.restaurant.dto.SuggestionResponse;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.service.BusinessRules.DINING_DURATION_HOURS;
import static com.restaurant.service.BusinessRules.SUGGESTION_LIMIT;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;
    private static final int TIME_SLOT_INTERVAL = 1;

    public RestaurantService(RestaurantRepository restaurantRepository, ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return mapToResponse(restaurant);
    }

    public RestaurantResponse createRestaurant(RestaurantCreateRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhoneNumber(request.phoneNumber());
        restaurant.setOpenTime(request.openTime());
        restaurant.setCloseTime(request.closeTime());

        request.tables().forEach(tableRequest -> restaurant.addTable(mapToEntity(tableRequest)));

        Restaurant saved = restaurantRepository.save(restaurant);
        return mapToResponse(saved);
    }

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        List<RestaurantTable> tables = restaurant.getTables();
        List<LocalTime> availableTimes = generateTimeSlots(restaurant.getOpenTime(), restaurant.getCloseTime()).stream()
                .filter(time -> isAnyTableFree(tables, date, time))
                .collect(Collectors.toList());

        return new AvailabilityResponse(restaurantId, availableTimes);
    }

    public SuggestionResponse getSuggestions(Long restaurantId, LocalDate date, Integer guests, LocalTime preferredTime) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        List<RestaurantTable> tables = restaurant.getTables();
        List<LocalTime> slots = generateTimeSlots(restaurant.getOpenTime(), restaurant.getCloseTime());
        List<LocalTime> available = slots.stream()
                .filter(time -> isAnyTableFreeForGuests(tables, date, time, guests))
                .collect(Collectors.toList());

        List<LocalTime> ordered = preferredTime == null
                ? available.stream().sorted().toList()
                : available.stream()
                    .sorted((a, b) -> {
                        long da = Math.abs(ChronoUnit.MINUTES.between(a, preferredTime));
                        long db = Math.abs(ChronoUnit.MINUTES.between(b, preferredTime));
                        return da != db ? Long.compare(da, db) : a.compareTo(b);
                    })
                    .toList();

        List<LocalTime> top = ordered.size() > SUGGESTION_LIMIT ? ordered.subList(0, SUGGESTION_LIMIT) : ordered;
        return new SuggestionResponse(restaurantId, top);
    }

    private List<LocalTime> generateTimeSlots(LocalTime open, LocalTime close) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime cursor = open;
        while (!cursor.plusHours(DINING_DURATION_HOURS).isAfter(close)) {
            slots.add(cursor);
            cursor = cursor.plusHours(TIME_SLOT_INTERVAL);
        }
        return slots;
    }

    private boolean isAnyTableFree(List<RestaurantTable> tables, LocalDate date, LocalTime time) {
        for (RestaurantTable table : tables) {
            List<Reservation> existingReservations = reservationRepository.findByTableIdAndReservationDate(table.getId(), date);
            boolean free = existingReservations.stream()
                    .filter(res -> res.getStatus() != ReservationStatus.CANCELLED)
                    .noneMatch(res -> overlaps(time, res.getReservationTime()));
            if (free) {
                return true;
            }
        }
        return false;
    }

    private boolean isAnyTableFreeForGuests(List<RestaurantTable> tables, LocalDate date, LocalTime time, Integer guests) {
        for (RestaurantTable table : tables) {
            if (table.getCapacity() < guests) {
                continue;
            }
            List<Reservation> existingReservations = reservationRepository.findByTableIdAndReservationDate(table.getId(), date);
            boolean free = existingReservations.stream()
                    .filter(res -> res.getStatus() != ReservationStatus.CANCELLED)
                    .noneMatch(res -> overlaps(time, res.getReservationTime()));
            if (free) {
                return true;
            }
        }
        return false;
    }

    private boolean overlaps(LocalTime requested, LocalTime existing) {
        return requested.isBefore(existing.plusHours(DINING_DURATION_HOURS)) &&
                requested.plusHours(DINING_DURATION_HOURS).isAfter(existing);
    }

    private RestaurantTable mapToEntity(RestaurantTableRequest request) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.tableNumber());
        table.setCapacity(request.capacity());
        return table;
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<RestaurantTableResponse> tableResponses = restaurant.getTables().stream()
                .map(this::mapTableToResponse)
                .collect(Collectors.toList());

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpenTime(),
                restaurant.getCloseTime(),
                tableResponses
        );
    }

    private RestaurantTableResponse mapTableToResponse(RestaurantTable table) {
        return new RestaurantTableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity()
        );
    }
}
