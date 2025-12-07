package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.response.*;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.RestaurantTableRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.reservationapi.constants.ReservationConstants.RESERVATION_DURATION_HOURS;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public RestaurantResponse createRestaurant(
            CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        if (request.getTables() != null && !request.getTables().isEmpty()) {
            List<RestaurantTable> tables = request.getTables().stream()
                .map(tableRequest -> {
                    RestaurantTable table = new RestaurantTable();
                    table.setTableNumber(tableRequest.getTableNumber());
                    table.setCapacity(tableRequest.getCapacity());
                    table.setRestaurant(savedRestaurant);
                    return table;
                })
                .collect(Collectors.toList());
            
            tableRepository.saveAll(tables);
        }

        return mapToResponse(savedRestaurant);
    }

    @Transactional
    public RestaurantResponse updateRestaurant(Long id, CreateRestaurantRequest request) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());

        if (request.getTables() != null) {
            // Clear existing tables
            restaurant.getTables().clear();
            
            // Add new tables
            List<RestaurantTable> newTables = request.getTables().stream()
                .map(tableRequest -> {
                    RestaurantTable table = new RestaurantTable();
                    table.setTableNumber(tableRequest.getTableNumber());
                    table.setCapacity(tableRequest.getCapacity());
                    table.setRestaurant(restaurant);
                    return table;
                })
                .collect(Collectors.toList());
            
            restaurant.getTables().addAll(newTables);
        }

        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(updatedRestaurant);
    }

    @Transactional
    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + id);
        }
        restaurantRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        return mapToResponse(restaurant);
    }

    @Transactional(readOnly = true)
    public RestaurantDetailResponse getRestaurantDetails(Long id) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        List<RestaurantTable> tables = tableRepository
                .findByRestaurantId(id);

        List<TableResponse> tableResponses = tables.stream()
                .map(table -> new TableResponse(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity()))
                .collect(Collectors.toList());

        return new RestaurantDetailResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tableResponses);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long id, LocalDate date) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        List<RestaurantTable> tables = tableRepository
                .findByRestaurantId(id);

        List<AvailabilityResponse.TableAvailability> availableTables = new ArrayList<>();

        for (RestaurantTable table : tables) {
            List<String> availableSlots = getAvailableTimeSlots(
                    table, date, restaurant);

            if (!availableSlots.isEmpty()) {
                availableTables.add(
                        new AvailabilityResponse.TableAvailability(
                                table.getId(),
                                table.getTableNumber(),
                                table.getCapacity(),
                                availableSlots));
            }
        }

        return new AvailabilityResponse(
                restaurant.getId(),
                restaurant.getName(),
                date,
                availableTables);
    }

    private List<String> getAvailableTimeSlots(
            RestaurantTable table,
            LocalDate date,
            Restaurant restaurant) {
        List<String> slots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        while (isWithinOperatingHours(currentTime, closingTime)) {
            if (isSlotAvailable(table.getId(), date, currentTime)) {
                slots.add(currentTime.toString());
            }
            
            // Check if adding hours would exceed 24 hours (wrap around midnight)
            if (currentTime.getHour() + RESERVATION_DURATION_HOURS >= 24) {
                break;
            }
            currentTime = currentTime.plusHours(RESERVATION_DURATION_HOURS);
        }

        return slots;
    }

    private boolean isWithinOperatingHours(
            LocalTime slotTime, 
            LocalTime closingTime) {
        // Check if adding hours would exceed 24 hours (wrap around midnight)
        if (slotTime.getHour() + RESERVATION_DURATION_HOURS >= 24) {
            return false;
        }
        
        LocalTime slotEndTime = slotTime.plusHours(RESERVATION_DURATION_HOURS);
        return !slotEndTime.isAfter(closingTime);
    }

    private boolean isSlotAvailable(
            Long tableId, 
            LocalDate date, 
            LocalTime slotTime) {
        LocalDateTime slotStart = LocalDateTime.of(date, slotTime);
        LocalDateTime slotEnd = slotStart.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository
                .findConflictingReservations(tableId, slotStart, slotEnd);

        return conflicts.isEmpty();
    }

    @Transactional(readOnly = true)
    public Restaurant findRestaurantOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found with id: " + id));
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime());
    }
}
