package com.restaurant.service;

import com.restaurant.dto.mapper.DtoMapper;
import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantResponse.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.util.Constants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantServiceImpl implements RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    
    public RestaurantServiceImpl(
            RestaurantRepository restaurantRepository,
            TableRepository tableRepository,
            ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }
    
    @Override
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhone(request.phone());
        restaurant.setOpeningTime(request.openingTime());
        restaurant.setClosingTime(request.closingTime());
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return DtoMapper.toRestaurantResponse(savedRestaurant);
    }
    
    @Override
    public TableResponse createTable(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));
        
        Table table = new Table();
        table.setTableNumber(request.tableNumber());
        table.setCapacity(request.capacity());
        table.setRestaurant(restaurant);
        
        Table savedTable = tableRepository.save(table);
        return DtoMapper.toTableResponse(savedTable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return DtoMapper.toRestaurantResponseList(restaurants);
    }
    
    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return DtoMapper.toRestaurantResponse(restaurant);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        return tables.stream()
                .map(DtoMapper::toTableResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));
        
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        if (tables.isEmpty()) {
            return new ArrayList<>();
        }
        
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        List<String> availableTimeSlots = new ArrayList<>();
        LocalTime currentTime = openingTime;
        
        while (currentTime.plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS)
                .isBefore(closingTime.plusMinutes(1))) {
            
            LocalTime slotEndTime = currentTime.plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS);
            boolean isAvailable = isTimeSlotAvailable(tables, date, currentTime, slotEndTime);
            
            if (isAvailable) {
                availableTimeSlots.add(currentTime.toString());
            }
            
            currentTime = currentTime.plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS);
        }
        
        return availableTimeSlots;
    }
    
    private boolean isTimeSlotAvailable(
            List<Table> tables, LocalDate date, LocalTime startTime, LocalTime endTime) {
        
        for (Table table : tables) {
            List<Reservation> activeReservations = reservationRepository
                    .findActiveReservationsByTableAndDate(
                            table.getId(),
                            date,
                            ReservationStatus.CANCELLED
                    );
            
            boolean hasConflict = activeReservations.stream()
                    .anyMatch(reservation -> isTimeSlotOverlapping(
                            reservation.getReservationTime(),
                            reservation.getReservationTime()
                                    .plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS),
                            startTime,
                            endTime
                    ));
            
            if (!hasConflict) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean isTimeSlotOverlapping(
            LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}

