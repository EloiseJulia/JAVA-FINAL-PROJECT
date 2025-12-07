package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.reservation_api.service.constant.RestaurantConstants.*;

@Service
@Transactional
public class ReservationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReservationService.class);
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;
    
    public ReservationService(ReservationRepository reservationRepository,
                            CustomerRepository customerRepository,
                            RestaurantTableRepository tableRepository,
                            RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }
    
    public ReservationResponse createReservation(CreateReservationRequest request) {
        logger.debug("Creating reservation for customer: {}, restaurant: {}", 
                     request.getCustomerId(), request.getRestaurantId());
        
        validateReservationRequest(request);
        
        Customer customer = getCustomerById(request.getCustomerId());
        RestaurantTable table = getTableById(request.getTableId());
        Restaurant restaurant = validateRestaurantAndTable(request.getRestaurantId(), table);
        
        validateBusinessRules(request, table, restaurant);
        
        checkForConflicts(request, table);
        
        Reservation reservation = buildReservation(request, customer, table);
        reservation = reservationRepository.save(reservation);
        
        logger.info("Reservation created successfully with id: {}", reservation.getId());
        return mapToResponse(reservation);
    }
    
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        logger.debug("Fetching reservation with id: {}", id);
        
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESERVATION_NOT_FOUND + id));
        
        return mapToResponse(reservation);
    }
    
    public ReservationResponse cancelReservation(Long id) {
        logger.debug("Cancelling reservation with id: {}", id);
        
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESERVATION_NOT_FOUND + id));
        
        validateCancellation(reservation);
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation = reservationRepository.save(reservation);
        
        logger.info("Reservation cancelled successfully with id: {}", id);
        return mapToResponse(reservation);
    }
    
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        logger.debug("Fetching reservations for customer id: {}", customerId);
        
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException(ERROR_CUSTOMER_NOT_FOUND + customerId);
        }
        
        return reservationRepository.findCustomerReservationsWithDetails(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getReservationDate().isBefore(LocalDate.now())) {
            throw new ValidationException(ERROR_PAST_RESERVATION);
        }
        
        if (request.getReservationDate().equals(LocalDate.now()) &&
            request.getStartTime().isBefore(LocalTime.now())) {
            throw new ValidationException(ERROR_PAST_RESERVATION);
        }
    }
    
    private Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_CUSTOMER_NOT_FOUND + customerId));
    }
    
    private RestaurantTable getTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_TABLE_NOT_FOUND + tableId));
    }
    
    private Restaurant validateRestaurantAndTable(Long restaurantId, RestaurantTable table) {
        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new ValidationException("Table does not belong to the specified restaurant");
        }
        
        return table.getRestaurant();
    }
    
    private void validateBusinessRules(CreateReservationRequest request, 
                                      RestaurantTable table, 
                                      Restaurant restaurant) {
        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new ValidationException(ERROR_CAPACITY_EXCEEDED);
        }
        
        LocalTime endTime = request.getStartTime().plusHours(TIME_SLOT_DURATION_HOURS);
        if (request.getStartTime().isBefore(restaurant.getOpeningTime()) ||
            endTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(ERROR_OUTSIDE_HOURS);
        }
    }
    
    private void checkForConflicts(CreateReservationRequest request, RestaurantTable table) {
        LocalTime endTime = request.getStartTime().plusHours(TIME_SLOT_DURATION_HOURS);
        
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(),
                request.getReservationDate(),
                request.getStartTime(),
                endTime,
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
        );
        
        if (!conflicts.isEmpty()) {
            throw new ConflictException(ERROR_DOUBLE_BOOKING);
        }
    }
    
    private Reservation buildReservation(CreateReservationRequest request, 
                                        Customer customer, 
                                        RestaurantTable table) {
        LocalTime endTime = request.getStartTime().plusHours(TIME_SLOT_DURATION_HOURS);
        
        return new Reservation(
                request.getReservationDate(),
                request.getStartTime(),
                endTime,
                request.getNumberOfGuests(),
                customer,
                table
        );
    }
    
    private void validateCancellation(Reservation reservation) {
        if (!reservation.isCancellable()) {
            throw new ValidationException(ERROR_INVALID_CANCELLATION);
        }
        
        LocalDateTime reservationDateTime = LocalDateTime.of(
                reservation.getReservationDate(), reservation.getStartTime());
        
        if (LocalDateTime.now().plusHours(1).isAfter(reservationDateTime)) {
            throw new ValidationException("Cannot cancel reservation within 1 hour of start time");
        }
    }
    
    private ReservationResponse mapToResponse(Reservation reservation) {
        ReservationResponse.CustomerSummary customerSummary = new ReservationResponse.CustomerSummary(
                reservation.getCustomer().getId(),
                reservation.getCustomer().getName(),
                reservation.getCustomer().getEmail()
        );
        
        ReservationResponse.TableSummary tableSummary = new ReservationResponse.TableSummary(
                reservation.getTable().getId(),
                reservation.getTable().getTableNumber(),
                reservation.getTable().getCapacity()
        );
        
        ReservationResponse.RestaurantSummary restaurantSummary = new ReservationResponse.RestaurantSummary(
                reservation.getTable().getRestaurant().getId(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getTable().getRestaurant().getPhoneNumber()
        );
        
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                customerSummary,
                tableSummary,
                restaurantSummary,
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}