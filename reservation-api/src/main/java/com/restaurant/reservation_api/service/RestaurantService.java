package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.ERROR_RESTAURANT_NOT_FOUND;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.MAX_PARTY_SIZE;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.MIN_PARTY_SIZE;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.TIME_FORMAT;
import static com.restaurant.reservation_api.service.constant.RestaurantConstants.TIME_SLOT_DURATION_HOURS;

@Service
@Transactional
public class RestaurantService {
    
    private static final Logger logger = LoggerFactory.getLogger(RestaurantService.class);
    
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(TIME_FORMAT);
    
    public RestaurantService(RestaurantRepository restaurantRepository,
                           RestaurantTableRepository tableRepository,
                           ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }
    
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        logger.debug("Fetching all restaurants");
        return restaurantRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        logger.debug("Fetching restaurant with id: {}", id);
        Restaurant restaurant = restaurantRepository.findByIdWithTables(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESTAURANT_NOT_FOUND + id));
        return mapToResponse(restaurant);
    }
    
    public Restaurant createRestaurant(CreateRestaurantRequest request) {
        logger.debug("Creating new restaurant: {}", request.getName());
        validateRestaurantHours(request.getOpeningTime(), request.getClosingTime());
        
        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getPhoneNumber(),
                request.getOpeningTime(),
                request.getClosingTime()
        );
        
        return restaurantRepository.save(restaurant);
    }
    
    public RestaurantTable addTableToRestaurant(CreateTableRequest request) {
        logger.debug("Adding table to restaurant with id: {}", request.getRestaurantId());
        
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESTAURANT_NOT_FOUND + request.getRestaurantId()));
        
        validateTableNumberUnique(request.getTableNumber());
        
        RestaurantTable table = new RestaurantTable(
                request.getTableNumber(),
                request.getCapacity(),
                restaurant
        );
        
        restaurant.getTables().add(table);
        return tableRepository.save(table);
    }
    
    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, 
                                                 LocalDate date, 
                                                 Integer partySize) {
        logger.debug("Checking availability for restaurantId: {}, date: {}, partySize: {}", 
                     restaurantId, date, partySize);
        
        validateAvailabilityRequest(date, partySize);
        
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESTAURANT_NOT_FOUND + restaurantId));
        
        List<RestaurantTable> suitableTables = tableRepository
                .findByRestaurantAndCapacity(restaurantId, partySize);
        
        if (suitableTables.isEmpty()) {
            return createEmptyAvailabilityResponse(restaurant, date, partySize);
        }
        
        List<Reservation> reservations = reservationRepository.findByRestaurantAndDate(
                restaurantId, date, List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
        
        List<AvailabilityResponse.TimeSlot> timeSlots = generateTimeSlots(
                restaurant.getOpeningTime(), restaurant.getClosingTime());
        
        List<AvailabilityResponse.TimeSlot> availableSlots = timeSlots.stream()
                .map(slot -> calculateAvailableTables(slot, suitableTables, reservations))
                .filter(slot -> !slot.getAvailableTables().isEmpty())
                .collect(Collectors.toList());
        
        return new AvailabilityResponse(
                restaurantId,
                restaurant.getName(),
                date.toString(),
                partySize,
                availableSlots
        );
    }
    
    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<RestaurantResponse.TableResponse> tables = restaurant.getTables().stream()
                .map(table -> new RestaurantResponse.TableResponse(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity()
                ))
                .collect(Collectors.toList());
        
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tables
        );
    }
    
    private void validateRestaurantHours(LocalTime openingTime, LocalTime closingTime) {
        if (openingTime.isAfter(closingTime)) {
            throw new ValidationException("Opening time must be before closing time");
        }
    }
    
    private void validateTableNumberUnique(String tableNumber) {
        if (tableRepository.findByTableNumber(tableNumber).isPresent()) {
            throw new ConflictException("Table number already exists: " + tableNumber);
        }
    }
    
    private void validateAvailabilityRequest(LocalDate date, Integer partySize) {
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot check availability for past dates");
        }
        if (partySize < MIN_PARTY_SIZE || partySize > MAX_PARTY_SIZE) {
            throw new ValidationException(
                    String.format("Party size must be between %d and %d", 
                    MIN_PARTY_SIZE, MAX_PARTY_SIZE));
        }
    }
    
    private AvailabilityResponse createEmptyAvailabilityResponse(
            Restaurant restaurant, LocalDate date, Integer partySize) {
        return new AvailabilityResponse(
                restaurant.getId(),
                restaurant.getName(),
                date.toString(),
                partySize,
                List.of()
        );
    }
    
    private List<AvailabilityResponse.TimeSlot> generateTimeSlots(
            LocalTime openingTime, LocalTime closingTime) {
        List<AvailabilityResponse.TimeSlot> slots = new ArrayList<>();
        LocalTime current = openingTime;
        
        while (current.plusHours(TIME_SLOT_DURATION_HOURS).isBefore(closingTime) ||
               current.plusHours(TIME_SLOT_DURATION_HOURS).equals(closingTime)) {
            LocalTime endTime = current.plusHours(TIME_SLOT_DURATION_HOURS);
            
            slots.add(new AvailabilityResponse.TimeSlot(
                    current.format(TIME_FORMATTER),
                    endTime.format(TIME_FORMATTER),
                    new ArrayList<>()
            ));
            
            current = current.plusHours(TIME_SLOT_DURATION_HOURS);
        }
        
        return slots;
    }
    
    private AvailabilityResponse.TimeSlot calculateAvailableTables(
            AvailabilityResponse.TimeSlot slot,
            List<RestaurantTable> tables,
            List<Reservation> reservations) {
        
        List<AvailabilityResponse.AvailableTable> availableTables = tables.stream()
                .filter(table -> isTableAvailable(table, slot, reservations))
                .map(table -> new AvailabilityResponse.AvailableTable(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity()
                ))
                .collect(Collectors.toList());
        
        slot.setAvailableTables(availableTables);
        return slot;
    }
    
    private boolean isTableAvailable(RestaurantTable table, 
                                    AvailabilityResponse.TimeSlot slot,
                                    List<Reservation> reservations) {
        LocalTime startTime = LocalTime.parse(slot.getStartTime(), TIME_FORMATTER);
        LocalTime endTime = LocalTime.parse(slot.getEndTime(), TIME_FORMATTER);
        
        return reservations.stream()
                .filter(r -> r.getTable().getId().equals(table.getId()))
                .noneMatch(r -> isTimeOverlap(startTime, endTime, r.getStartTime(), r.getEndTime()));
    }
    
    private boolean isTimeOverlap(LocalTime start1, LocalTime end1, 
                                 LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }
}