package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.Constants;

import static com.restaurant.reservation_api.config.Constants.MIN_GUESTS_FOR_AVAILABILITY_CHECK;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    private final TableService tableService;
    private final AvailabilityService availabilityService;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerService customerService,
                              RestaurantService restaurantService,
                              TableService tableService,
                              AvailabilityService availabilityService) {
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
        this.tableService = tableService;
        this.availabilityService = availabilityService;
    }

    /**
     * Creates a new reservation after validating date/time, operating hours, and table availability.
     * Automatically assigns an available table that can accommodate the number of guests.
     */
    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationDateTime(request.reservationDateTime());
        
        Customer customer = customerService.getCustomerEntity(request.customerId());
        Restaurant restaurant = restaurantService.getRestaurantEntity(request.restaurantId());
        
        validateRestaurantOperatingHours(restaurant, request.reservationDateTime());
        
        Table table = findAvailableTable(restaurant, request.reservationDateTime(), request.numberOfGuests());
        
        Reservation reservation = new Reservation();
        reservation.setReservationDateTime(request.reservationDateTime());
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.PENDING);
        
        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = getReservationEntity(id);
        return mapToResponse(reservation);
    }

    /**
     * Gets the reservation entity with customer relationship loaded.
     * Used for authorization checks that need to access customer information.
     * The customer relationship is accessed within the transaction to ensure it's loaded.
     */
    @Transactional(readOnly = true)
    public Reservation getReservationEntity(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation with id " + id + " not found"));
        // Access customer to ensure it's loaded within transaction (prevents LazyInitializationException)
        reservation.getCustomer().getId();
        return reservation;
    }

    /**
     * Cancels a reservation if it's in a cancellable state (PENDING or CONFIRMED).
     * Completed or already cancelled reservations cannot be cancelled.
     */
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation with id " + id + " not found"));
        
        if (!reservation.canBeCancelled()) {
            throw new ConflictException("Cannot cancel reservation with status: " + reservation.getStatus());
        }
        
        reservation.cancel();
        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.validateCustomerExists(customerId);
        return reservationRepository.findByCustomerIdOrderByReservationDateTimeDesc(customerId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Checks if any table is available for the given restaurant and time slot.
     * Returns true if at least one table is available, false otherwise.
     */
    @Transactional(readOnly = true)
    public boolean checkAvailability(Long restaurantId, LocalDateTime reservationDateTime) {
        Restaurant restaurant = restaurantService.getRestaurantEntity(restaurantId);
        List<Table> availableTables = tableService.findAvailableTablesForReservation(
                restaurantId, reservationDateTime, MIN_GUESTS_FOR_AVAILABILITY_CHECK);
        
        int slotDuration = Constants.RESERVATION_SLOT_DURATION_HOURS;
        return availableTables.stream()
                .anyMatch(table -> availabilityService.checkTableAvailability(table, reservationDateTime, slotDuration));
    }

    private void validateReservationDateTime(LocalDateTime reservationDateTime) {
        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot make reservation for a past date/time");
        }
    }

    /**
     * Validates that the reservation time is within restaurant operating hours.
     * Ensures the entire reservation slot (including duration) fits within operating hours.
     */
    private void validateRestaurantOperatingHours(Restaurant restaurant, LocalDateTime reservationDateTime) {
        LocalTime reservationTime = reservationDateTime.toLocalTime();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        // Validate that reservation time is within operating hours
        // Note: Current implementation does not support cross-day operations (closingTime < openingTime)
        // Reservation time must be >= openingTime and <= (closingTime - slotDuration)
        // This ensures the reservation completes within operating hours
        LocalTime latestReservationTime = closingTime.minusHours(Constants.RESERVATION_SLOT_DURATION_HOURS);
        
        if (reservationTime.isBefore(openingTime) || reservationTime.isAfter(latestReservationTime)) {
            throw new ValidationException("Reservation time is outside restaurant operating hours");
        }
    }

    /**
     * Finds an available table that can accommodate the number of guests and has no time conflicts.
     * First filters by capacity, then checks for time slot availability.
     */
    private Table findAvailableTable(Restaurant restaurant, LocalDateTime reservationDateTime, int numberOfGuests) {
        List<Table> candidateTables = tableService.findAvailableTablesForReservation(
                restaurant.getId(), reservationDateTime, numberOfGuests);
        
        if (candidateTables.isEmpty()) {
            throw new ValidationException("Number of guests exceeds the capacity of all available tables");
        }
        
        int slotDuration = Constants.RESERVATION_SLOT_DURATION_HOURS;
        Table availableTable = candidateTables.stream()
                .filter(table -> availabilityService.checkTableAvailability(table, reservationDateTime, slotDuration))
                .findFirst()
                .orElseThrow(() -> new ConflictException("No available tables for the requested time slot"));
        
        return availableTable;
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationDateTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                reservation.getCustomer().getId(),
                reservation.getTable().getId(),
                reservation.getTable().getRestaurant().getId(),
                reservation.getCreatedAt()
        );
    }
}

