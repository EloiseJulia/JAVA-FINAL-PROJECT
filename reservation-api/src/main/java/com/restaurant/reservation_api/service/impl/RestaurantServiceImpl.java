package com.restaurant.reservation_api.service.impl;

import com.restaurant.reservation_api.dto.response.AvailabilitySlotResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.dto.response.TimeSlotResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import com.restaurant.reservation_api.service.RestaurantService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RestaurantServiceImpl implements RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository; 
    private final ReservationRepository reservationRepository;
    private final TimeSlotRepository timeSlotRepository;

    public RestaurantServiceImpl(
        RestaurantRepository restaurantRepository,
        DiningTableRepository diningTableRepository, 
        ReservationRepository reservationRepository,
        TimeSlotRepository timeSlotRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository; 
        this.reservationRepository = reservationRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Override
    public List<RestaurantSummaryResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::convertToSummary)
                .collect(Collectors.toList());
    }

    @Override
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    @Override
    public List<AvailabilitySlotResponse> checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        List<TimeSlot> timeSlots = timeSlotRepository.findAllByOrderByStartTimeAsc();
        List<DiningTable> tables = diningTableRepository.findByRestaurantId(restaurantId);
    
        return timeSlots.stream()
                .map(slot -> {
                    List<DiningTable> availableTables = tables.stream()
                            .filter(table -> !reservationRepository.existsByTableAndDateAndTimeSlotId(
                                table, date, slot.getId()
                            ))
                            .collect(Collectors.toList());
                    
                    if (!availableTables.isEmpty()) {
                        return createAvailabilityResponse(date, slot, availableTables);
                    }
                    return null;
                })
                .filter(Objects::nonNull) 
                .collect(Collectors.toList());
    }

    private AvailabilitySlotResponse createAvailabilityResponse(
        LocalDate date, TimeSlot timeSlot, List<DiningTable> availableTables
    ) {
        AvailabilitySlotResponse response = new AvailabilitySlotResponse();
        response.setDate(date);
        response.setTimeSlot(convertToTimeSlot(timeSlot));
        response.setAvailableTables(availableTables.stream()
            .map(this::convertToTable)
            .collect(Collectors.toList()));
        return response;
    }

    private RestaurantSummaryResponse convertToSummary(Restaurant restaurant) {
        RestaurantSummaryResponse response = new RestaurantSummaryResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setOpeningHours(restaurant.getOpeningHours());
        return response;
    }

    private TimeSlotResponse convertToTimeSlot(TimeSlot timeSlot) {
        TimeSlotResponse response = new TimeSlotResponse();
        response.setId(timeSlot.getId());
        response.setStartTime(timeSlot.getStartTime());
        response.setDurationMinutes(timeSlot.getDurationMinutes());
        response.setLabel(timeSlot.getLabel());
        return response;
    }

    private TableResponse convertToTable(DiningTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        return response;
    }
}