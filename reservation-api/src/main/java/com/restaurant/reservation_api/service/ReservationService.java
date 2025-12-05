package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for Reservation business logic
 * Handles reservation operations, availability checking, and conflict detection
 */
@Service
@Transactional
public class ReservationService {
    private static final int RESERVATION_DURATION_HOURS = 2;
    private static final String RESERVATION_NOT_FOUND = "Reservation not found with id: ";

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private CustomerService customerService;

    /**
     * Get all reservations
     * 
     * @return list of all reservations
     */
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    /**
     * Get a reservation by ID
     * 
     * @param id the reservation ID
     * @return the reservation
     * @throws ResourceNotFoundException if reservation not found
     */
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    /**
     * Get all reservations for a specific customer
     * 
     * @param customerId the customer ID
     * @return list of customer's reservations
     */
    public List<Reservation> getReservationsByCustomerId(Long customerId) {
        customerService.getCustomerById(customerId); // Verify customer exists
        return reservationRepository.findByCustomerId(customerId);
    }

    /**
     * Create a new reservation with comprehensive validations
     * 
     * Validates:
     * 1. Reservation is not in the past
     * 2. Guest count does not exceed table capacity
     * 3. Reservation time is within restaurant operating hours
     * 4. No double-booking (time conflict with existing reservations)
     * 
     * @param reservation the reservation to create
     * @return the created reservation
     * @throws ResourceNotFoundException if table or customer not found
     * @throws ConflictException         if any business rule is violated
     */
    public Reservation createReservation(Reservation reservation) {
        // Validate reservation is not in the past
        if (reservation.getReservationDateTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot create reservation for past date/time");
        }

        // Get and validate table exists
        Table table = tableRepository.findById(reservation.getTable().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Table", reservation.getTable().getId()));

        // Get and validate customer exists
        customerService.getCustomerById(reservation.getCustomer().getId());

        // Get restaurant to validate operating hours
        Restaurant restaurant = table.getRestaurant();

        // Validate guest count does not exceed table capacity
        if (reservation.getNumberOfGuests() > table.getCapacity()) {
            throw new BusinessException("Number of guests (" + reservation.getNumberOfGuests() +
                    ") exceeds table capacity (" + table.getCapacity() + ")");
        }

        // Validate reservation is within restaurant operating hours
        validateReservationWithinOperatingHours(reservation.getReservationDateTime(), restaurant);

        // Check for double-booking/time conflicts
        validateNoConflictingReservations(table.getId(), reservation.getReservationDateTime());

        // Set initial status if not set
        if (reservation.getStatus() == null) {
            reservation.setStatus(ReservationStatus.PENDING);
        }

        return reservationRepository.save(reservation);
    }

    /**
     * Update a reservation
     * Only allows updating number of guests and status for existing reservations
     * 
     * @param id                 the reservation ID
     * @param reservationDetails the updated reservation details
     * @return the updated reservation
     * @throws ResourceNotFoundException if reservation not found
     * @throws ConflictException         if update violates business rules
     */
    public Reservation updateReservation(Long id, Reservation reservationDetails) {
        Reservation reservation = getReservationById(id);

        // Validate guest count if being updated
        if (reservationDetails.getNumberOfGuests() != null) {
            if (reservationDetails.getNumberOfGuests() > reservation.getTable().getCapacity()) {
                throw new BusinessException("Cannot update: guest count exceeds table capacity");
            }
            reservation.setNumberOfGuests(reservationDetails.getNumberOfGuests());
        }

        // Update status if provided
        if (reservationDetails.getStatus() != null) {
            validateStatusTransition(reservation.getStatus(), reservationDetails.getStatus());
            reservation.setStatus(reservationDetails.getStatus());
        }

        return reservationRepository.save(reservation);
    }

    /**
     * Cancel a reservation
     * Only PENDING and CONFIRMED reservations can be cancelled
     * 
     * @param id the reservation ID
     * @return the cancelled reservation
     * @throws ResourceNotFoundException if reservation not found
     * @throws ConflictException         if reservation cannot be cancelled
     */
    public Reservation cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (!reservation.canBeCancelled()) {
            throw new BusinessException("Cannot cancel reservation with status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    /**
     * Get available tables for a restaurant on a specific date/time
     * 
     * @param restaurantId        the restaurant ID
     * @param reservationDateTime the desired reservation date/time
     * @param numberOfGuests      the number of guests
     * @return list of available tables
     * @throws ResourceNotFoundException if restaurant not found
     * @throws ConflictException         if time is outside operating hours
     */
    public List<Table> getAvailableTables(Long restaurantId, LocalDateTime reservationDateTime,
            Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);

        // Validate time is within operating hours
        validateReservationWithinOperatingHours(reservationDateTime, restaurant);

        // Get tables with sufficient capacity
        List<Table> availableTables = tableRepository.findAvailableTablesByCapacity(restaurantId, numberOfGuests);

        // Filter out tables with conflicting reservations
        availableTables.removeIf(table -> hasConflictingReservation(table.getId(), reservationDateTime));

        return availableTables;
    }

    /**
     * Validate that reservation time is within restaurant operating hours
     * 
     * @param reservationDateTime the reservation date/time
     * @param restaurant          the restaurant
     * @throws ConflictException if time is outside operating hours
     */
    private void validateReservationWithinOperatingHours(LocalDateTime reservationDateTime, Restaurant restaurant) {
        LocalDateTime reservationEnd = reservationDateTime.plusHours(RESERVATION_DURATION_HOURS);

        // Check if reservation ends on the next day (assuming no overnight operations)
        if (!reservationDateTime.toLocalDate().equals(reservationEnd.toLocalDate())) {
            throw new BusinessException("Reservation time must be within restaurant operating hours: " +
                    restaurant.getOpeningTime() + " to " + restaurant.getClosingTime());
        }

        // Check if start time is before opening or start time is after/at closing time
        if (reservationDateTime.toLocalTime().isBefore(restaurant.getOpeningTime()) ||
                !reservationDateTime.toLocalTime().isBefore(restaurant.getClosingTime())) {
            throw new BusinessException("Reservation time must be within restaurant operating hours: " +
                    restaurant.getOpeningTime() + " to " + restaurant.getClosingTime());
        }

        // Check if end time is after closing time
        if (reservationEnd.toLocalTime().isAfter(restaurant.getClosingTime())) {
            throw new BusinessException("Reservation time must be within restaurant operating hours: " +
                    restaurant.getOpeningTime() + " to " + restaurant.getClosingTime());
        }
    }

    /**
     * Check if a table has conflicting reservations at the given time
     * 
     * @param tableId             the table ID
     * @param reservationDateTime the proposed reservation date/time
     * @return true if conflict exists, false otherwise
     */
    private boolean hasConflictingReservation(Long tableId, LocalDateTime reservationDateTime) {
        LocalDateTime reservationEnd = reservationDateTime.plusHours(RESERVATION_DURATION_HOURS);
        List<Reservation> activeReservations = reservationRepository.findReservationsByTableIdActive(tableId);

        for (Reservation existing : activeReservations) {
            LocalDateTime existingEnd = existing.getReservationDateTime().plusHours(RESERVATION_DURATION_HOURS);
            // Check if time slots overlap
            if (reservationDateTime.isBefore(existingEnd)
                    && reservationEnd.isAfter(existing.getReservationDateTime())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validate that no conflicting reservations exist
     * Throws exception if a conflict is found
     * 
     * @param tableId             the table ID
     * @param reservationDateTime the proposed reservation date/time
     * @throws ConflictException if conflicting reservation exists
     */
    private void validateNoConflictingReservations(Long tableId, LocalDateTime reservationDateTime) {
        if (hasConflictingReservation(tableId, reservationDateTime)) {
            throw new ConflictException(
                    "Table is not available at the requested time. Please choose another table or time slot.");
        }
    }

    /**
     * Validate status transition
     * Ensures that only valid status transitions are allowed
     * 
     * @param currentStatus the current status
     * @param newStatus     the new status
     * @throws ConflictException if transition is invalid
     */
    private void validateStatusTransition(ReservationStatus currentStatus, ReservationStatus newStatus) {
        if (currentStatus.equals(newStatus)) {
            return; // No change, allow it
        }

        if (currentStatus == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot change status of a completed reservation");
        }

        if (currentStatus == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot change status of a cancelled reservation");
        }

        // Allow transitions: PENDING -> CONFIRMED, PENDING/CONFIRMED -> CANCELLED,
        // CONFIRMED -> COMPLETED
        if (currentStatus == ReservationStatus.PENDING && newStatus != ReservationStatus.CONFIRMED &&
                newStatus != ReservationStatus.CANCELLED) {
            throw new ConflictException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        if (currentStatus == ReservationStatus.CONFIRMED && newStatus != ReservationStatus.COMPLETED &&
                newStatus != ReservationStatus.CANCELLED) {
            throw new ConflictException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }
}
