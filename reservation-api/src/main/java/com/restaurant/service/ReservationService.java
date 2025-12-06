package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for reservation management operations.
 * Implements all business rules for reservations.
 */
@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantService restaurantService;
    private final CustomerService customerService;

    public ReservationService(ReservationRepository reservationRepository,
                             RestaurantService restaurantService,
                             CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.restaurantService = restaurantService;
        this.customerService = customerService;
    }

    /**
     * Create a new reservation with all business rule validations.
     */
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // Get and validate entities
        Customer customer = customerService.findCustomerById(request.getCustomerId());
        RestaurantTable table = restaurantService.findTableById(request.getTableId());
        Restaurant restaurant = table.getRestaurant();
        
        // Validate business rules
        validateReservationDate(request.getReservationDate(), request.getReservationTime());
        validateOpeningHours(restaurant, request.getReservationTime());
        validateTableCapacity(table, request.getNumberOfGuests());
        validateNoDoubleBooking(table.getId(), request.getReservationDate(), request.getReservationTime());
        
        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);
        
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(saved);
    }

    /**
     * Get reservation by ID.
     */
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return ReservationResponse.fromEntity(reservation);
    }

    /**
     * Get all reservations for a customer.
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        // Verify customer exists
        customerService.findCustomerById(customerId);
        
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(ReservationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Cancel a reservation.
     * Only PENDING or CONFIRMED reservations can be cancelled.
     */
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservationById(id);
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }
        
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(saved);
    }

    /**
     * Confirm a pending reservation.
     */
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservationById(id);
        
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException(
                    String.format("Cannot confirm reservation with status: %s", reservation.getStatus()));
        }
        
        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(saved);
    }

    /**
     * Mark a reservation as completed.
     */
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = findReservationById(id);
        
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException(
                    String.format("Cannot complete reservation with status: %s", reservation.getStatus()));
        }
        
        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(saved);
    }

    /**
     * Get all reservations for a restaurant on a specific date.
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getRestaurantReservationsByDate(Long restaurantId, LocalDate date) {
        // Verify restaurant exists
        restaurantService.findRestaurantById(restaurantId);
        
        return reservationRepository.findByRestaurantIdAndDate(restaurantId, date).stream()
                .map(ReservationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Find reservation entity by ID or throw exception.
     */
    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));
    }

    /**
     * Validate that reservation is not in the past.
     */
    private void validateReservationDate(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot make reservations for past dates or times");
        }
    }

    /**
     * Validate that reservation time is within restaurant opening hours.
     */
    private void validateOpeningHours(Restaurant restaurant, LocalTime reservationTime) {
        LocalTime endTime = reservationTime.plusHours(Reservation.SLOT_DURATION_HOURS);
        
        if (reservationTime.isBefore(restaurant.getOpeningTime())) {
            throw new ValidationException(
                    String.format("Restaurant opens at %s", restaurant.getOpeningTime()));
        }
        
        if (endTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(
                    String.format("Reservation would extend past closing time (%s)", restaurant.getClosingTime()));
        }
    }

    /**
     * Validate that number of guests doesn't exceed table capacity.
     */
    private void validateTableCapacity(RestaurantTable table, int numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                    String.format("Number of guests (%d) exceeds table capacity (%d)", 
                            numberOfGuests, table.getCapacity()));
        }
    }

    /**
     * Validate that there's no existing reservation for the same table at the same time.
     */
    private void validateNoDoubleBooking(Long tableId, LocalDate date, LocalTime time) {
        boolean hasConflict = reservationRepository.existsActiveReservation(tableId, date, time);
        
        if (hasConflict) {
            throw new ConflictException("This table is already booked for the requested time slot");
        }
    }
}
