package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.request.UpdateReservationRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.util.Constants;
import com.restaurant.reservation_api.util.TimeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;
    private final CustomerService customerService;
    
    private final List<ReservationStatus> activeStatuses = 
        Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
    
    public ReservationService(ReservationRepository reservationRepository,
                              RestaurantTableRepository tableRepository,
                              RestaurantService restaurantService,
                              CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
        this.customerService = customerService;
    }
    
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);
        
        RestaurantTable table = validateAndGetTable(request);
        Customer customer = customerService.findCustomerById(request.getCustomerId());
        
        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        
        Reservation savedReservation = reservationRepository.save(reservation);
        return convertToResponse(savedReservation);
    }
    
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return convertToResponse(reservation);
    }
    
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.findCustomerById(customerId); 
        
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ReservationResponse updateReservationStatus(Long id, 
                                                       UpdateReservationRequest request) {
        Reservation reservation = findReservationById(id);
        
        ReservationStatus newStatus = parseReservationStatus(request.getStatus());
        validateStatusTransition(reservation.getStatus(), newStatus);
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED && 
            newStatus == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }
        
        reservation.setStatus(newStatus);
        Reservation updatedReservation = reservationRepository.save(reservation);
        
        return convertToResponse(updatedReservation);
    }
    
    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, 
                                                  LocalDate date, 
                                                  LocalTime time,
                                                  Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        
        validateReservationTime(date, time, restaurant);
        
        // 检查时间段是否在营业时间内
        if (!TimeUtil.isTimeSlotWithinHours(time, 
                                           Constants.RESERVATION_DURATION_MINUTES,
                                           restaurant.getOpeningTime(),
                                           restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time slot is not within restaurant hours");
        }
        
        List<RestaurantTable> allTables = restaurant.getTables();
        List<RestaurantTable> availableTables = findAvailableTables(
            restaurantId, date, time, numberOfGuests, allTables);
        
        AvailabilityResponse response = new AvailabilityResponse();
        response.setAvailable(!availableTables.isEmpty());
        
        if (!availableTables.isEmpty()) {
            List<RestaurantTableResponse> tableResponses = availableTables.stream()
                    .map(RestaurantTableResponse::from)
                    .collect(Collectors.toList());
            response.setAvailableTables(tableResponses);
            response.setMessage("Tables available for " + numberOfGuests + " guests at " + time);
        } else {
            // 提供建议的替代时间
            List<LocalTime> suggestedTimes = suggestAlternativeTimes(restaurantId, date, numberOfGuests);
            if (!suggestedTimes.isEmpty()) {
                response.setMessage("No tables available for " + time + 
                                   ". Suggested times: " + suggestedTimes);
            } else {
                response.setMessage("No tables available for the requested date and party size");
            }
        }
        
        return response;
    }
    
    private void validateReservationRequest(CreateReservationRequest request) {
        Restaurant restaurant = restaurantService.findRestaurantById(request.getRestaurantId());
        
        validateReservationTime(request.getReservationDate(), 
                               request.getReservationTime(), 
                               restaurant);
        
        // 检查时间段是否在营业时间内
        if (!TimeUtil.isTimeSlotWithinHours(request.getReservationTime(), 
                                           Constants.RESERVATION_DURATION_MINUTES,
                                           restaurant.getOpeningTime(),
                                           restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time slot is not within restaurant hours");
        }
        
        validateNumberOfGuests(request.getNumberOfGuests());
    }
    
    private RestaurantTable validateAndGetTable(CreateReservationRequest request) {
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table", request.getTableId()));
        
        validateTableBelongsToRestaurant(table, request.getRestaurantId());
        validateTableCapacity(table, request.getNumberOfGuests());
        validateNoDoubleBooking(table, request.getReservationDate(), 
                               request.getReservationTime());
        
        return table;
    }
    
    private void validateReservationTime(LocalDate date, LocalTime time, Restaurant restaurant) {
        if (TimeUtil.isPastReservation(date, time)) {
            throw new ValidationException(Constants.ERROR_PAST_RESERVATION);
        }
        
        if (!TimeUtil.isWithinTimeRange(time, restaurant.getOpeningTime(), 
                                       restaurant.getClosingTime())) {
            throw new ValidationException(Constants.ERROR_OUTSIDE_HOURS);
        }
    }
    
    private void validateNumberOfGuests(Integer numberOfGuests) {
        if (numberOfGuests < Constants.MIN_GUESTS || 
            numberOfGuests > Constants.MAX_GUESTS) {
            throw new ValidationException(
                "Number of guests must be between " + Constants.MIN_GUESTS + 
                " and " + Constants.MAX_GUESTS);
        }
    }
    
    private void validateTableBelongsToRestaurant(RestaurantTable table, Long restaurantId) {
        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new ValidationException("Table does not belong to the specified restaurant");
        }
    }
    
    private void validateTableCapacity(RestaurantTable table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(Constants.ERROR_EXCEEDS_CAPACITY);
        }
    }
    
    private void validateNoDoubleBooking(RestaurantTable table, LocalDate date, LocalTime time) {
        List<Reservation> existingReservations = reservationRepository
            .findByTableAndReservationDate(table, date);

        boolean hasOverlap = existingReservations.stream()
            .filter(res -> activeStatuses.contains(res.getStatus()))
            .anyMatch(res -> 
                TimeUtil.isReservationOverlapping(
                    time, 
                    res.getReservationTime(), 
                    Constants.RESERVATION_DURATION_MINUTES,
                    Constants.BUFFER_TIME_MINUTES
                )
            );

        if (hasOverlap) {
            throw new ConflictException(Constants.ERROR_DOUBLE_BOOKING);
        }
    }
    
    private List<RestaurantTable> findAvailableTables(Long restaurantId,
                                                      LocalDate date,
                                                      LocalTime time,
                                                      Integer numberOfGuests,
                                                      List<RestaurantTable> allTables) {
        List<RestaurantTable> capacityFilteredTables = allTables.stream()
                .filter(table -> table.getCapacity() >= numberOfGuests)
                .collect(Collectors.toList());
        
        return capacityFilteredTables.stream()
                .filter(table -> isTableAvailable(table, date, time))
                .collect(Collectors.toList());
    }
    
    private boolean isTableAvailable(RestaurantTable table, 
                                     LocalDate date, 
                                     LocalTime time) {
        List<Reservation> existingReservations = reservationRepository
            .findByTableAndReservationDate(table, date);
        
        return existingReservations.stream()
                .filter(reservation -> activeStatuses.contains(reservation.getStatus()))
                .noneMatch(reservation -> 
                    TimeUtil.isReservationOverlapping(
                        time,
                        reservation.getReservationTime(),
                        Constants.RESERVATION_DURATION_MINUTES,
                        Constants.BUFFER_TIME_MINUTES
                    )
                );
    }
    
    private List<LocalTime> suggestAlternativeTimes(Long restaurantId, 
                                                    LocalDate date, 
                                                    Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        List<LocalTime> suggestions = new ArrayList<>();
        
        LocalTime currentTime = openingTime;
        while (currentTime.plusMinutes(Constants.RESERVATION_DURATION_MINUTES)
                          .isBefore(closingTime) || 
               currentTime.plusMinutes(Constants.RESERVATION_DURATION_MINUTES)
                          .equals(closingTime)) {
            
            boolean available = isTimeSlotAvailable(restaurantId, date, currentTime, numberOfGuests);
            if (available) {
                suggestions.add(currentTime);
                if (suggestions.size() >= 3) { 
                    break;
                }
            }
            
            currentTime = currentTime.plusMinutes(30);
        }
        
        return suggestions;
    }
    
    private boolean isTimeSlotAvailable(Long restaurantId, 
                                       LocalDate date, 
                                       LocalTime time,
                                       Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        
        if (!TimeUtil.isTimeSlotWithinHours(time, 
                                           Constants.RESERVATION_DURATION_MINUTES,
                                           restaurant.getOpeningTime(),
                                           restaurant.getClosingTime())) {
            return false;
        }
        
        List<RestaurantTable> allTables = restaurant.getTables();
        List<RestaurantTable> availableTables = findAvailableTables(
            restaurantId, date, time, numberOfGuests, allTables);
        
        return !availableTables.isEmpty();
    }
    
    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
    
    private void validateStatusTransition(ReservationStatus currentStatus, 
                                          ReservationStatus newStatus) {
        boolean isValidTransition = isValidStatusTransition(currentStatus, newStatus);
        
        if (!isValidTransition) {
            throw new ValidationException(Constants.ERROR_INVALID_STATUS_TRANSITION);
        }
    }
    
    private boolean isValidStatusTransition(ReservationStatus current, 
                                            ReservationStatus next) {
        switch (current) {
            case PENDING:
                return next == ReservationStatus.CONFIRMED || 
                       next == ReservationStatus.CANCELLED;
            case CONFIRMED:
                return next == ReservationStatus.COMPLETED || 
                       next == ReservationStatus.CANCELLED;
            case CANCELLED:
            case COMPLETED:
                return false;
            default:
                return false;
        }
    }
    
    private ReservationStatus parseReservationStatus(String status) {
        try {
            return ReservationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid reservation status: " + status);
        }
    }
    
    private ReservationResponse convertToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus().toString());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setTableId(reservation.getTable().getId());
        response.setRestaurantId(reservation.getTable().getRestaurant().getId());
        response.setCreatedAt(reservation.getCreatedAt());
        response.setUpdatedAt(reservation.getUpdatedAt());
        response.setReservationEndTime(reservation.getReservationTime()
                .plusMinutes(Constants.RESERVATION_DURATION_MINUTES));
        return response;
    }
    
}