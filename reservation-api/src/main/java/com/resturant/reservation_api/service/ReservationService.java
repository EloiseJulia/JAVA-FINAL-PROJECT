package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateReservationRequest;
import com.resturant.reservation_api.dto.request.UpdateReservationRequest;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.exception.CapacityExceededException;
import com.resturant.reservation_api.exception.ConflictException;
import com.resturant.reservation_api.exception.InvalidReservationTimeException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.exception.TableNotAvailableException;
import com.resturant.reservation_api.model.Customer;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.repository.CustomerRepository;
import com.resturant.reservation_api.repository.ReservationRepository;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Reservation management service - Core business logic
 */
@Service
@Transactional
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final AvailabilityService availabilityService;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository,
                              TableRepository tableRepository,
                              AvailabilityService availabilityService) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.availabilityService = availabilityService;
    }

    /**
     * Create reservation
     */
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. Validate customer exists
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        // 2. Validate restaurant exists
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));

        // 3. Validate reservation time
        availabilityService.validateReservationTime(request.getReservationTime());

        // 4. Check operating hours
        if (!availabilityService.isWithinOperatingHours(request.getReservationTime(), restaurant)) {
            throw new InvalidReservationTimeException("Restaurant is closed at this time");
        }

        // 5. Assign or validate table
        Table table;
        if (request.getTableId() != null) {
            // User specified table
            table = validateAndGetTable(request.getTableId(), request.getReservationTime(), request.getPartySize());
        } else {
            // Auto-assign table
            table = availabilityService.findBestAvailableTable(
                    request.getRestaurantId(),
                    request.getReservationTime(),
                    request.getPartySize());
            if (table == null) {
                throw new TableNotAvailableException(
                        "No available table for party size " + request.getPartySize() +
                        " at " + request.getReservationTime());
            }
        }

        // 6. Create reservation
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setPartySize(request.getPartySize());
        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    /**
     * Get all reservations
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        return reservations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Get reservation by ID
     */
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return toResponse(reservation);
    }

    /**
     * Get all customer reservations
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Get all restaurant reservations
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getRestaurantReservations(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        List<Reservation> reservations = reservationRepository.findByRestaurantId(restaurantId);
        return reservations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Update reservation
     */
    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        // Can only update incomplete reservations
        if (reservation.getStatus() == ReservationStatus.COMPLETED ||
            reservation.getStatus() == ReservationStatus.CANCELLED ||
            reservation.getStatus() == ReservationStatus.NO_SHOW) {
            throw new ConflictException("Cannot update reservation with status: " + reservation.getStatus());
        }

        // Update reservation time
        if (request.getReservationTime() != null) {
            availabilityService.validateReservationTime(request.getReservationTime());
            
            // Check if new time is available
            LocalDateTime endTime = request.getReservationTime().plusHours(RESERVATION_DURATION_HOURS);
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    reservation.getTable().getId(),
                    request.getReservationTime(),
                    endTime);
            
            // Exclude current reservation itself
            conflicts = conflicts.stream()
                    .filter(r -> !r.getId().equals(id))
                    .collect(Collectors.toList());
            
            if (!conflicts.isEmpty()) {
                throw new TableNotAvailableException(
                        reservation.getTable().getId(),
                        request.getReservationTime(),
                        endTime);
            }
            
            reservation.setReservationTime(request.getReservationTime());
        }

        // Update party size
        if (request.getPartySize() != null) {
            if (request.getPartySize() > reservation.getTable().getCapacity()) {
                throw new CapacityExceededException(
                        request.getPartySize(),
                        reservation.getTable().getCapacity());
            }
            reservation.setPartySize(request.getPartySize());
        }

        // Update special requests
        if (request.getSpecialRequests() != null) {
            reservation.setSpecialRequests(request.getSpecialRequests());
        }

        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Confirm reservation
     */
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Can only confirm PENDING reservations");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Cancel reservation
     */
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel completed reservation");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Complete reservation
     */
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Can only complete CONFIRMED reservations");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Mark as no-show
     */
    public ReservationResponse markAsNoShow(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Can only mark CONFIRMED reservations as NO_SHOW");
        }

        reservation.setStatus(ReservationStatus.NO_SHOW);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Validate and get table
     */
    private Table validateAndGetTable(Long tableId, LocalDateTime reservationTime, Integer partySize) {
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));

        // Check capacity
        if (partySize > table.getCapacity()) {
            throw new CapacityExceededException(partySize, table.getCapacity());
        }

        // Check availability
        if (!availabilityService.isTableAvailable(tableId, reservationTime, partySize)) {
            LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
            throw new TableNotAvailableException(tableId, reservationTime, endTime);
        }

        return table;
    }

    /**
     * Convert to response DTO
     */
    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getPartySize(),
                reservation.getStatus(),
                reservation.getSpecialRequests(),
                reservation.getCustomer().getName(),
                reservation.getCustomer().getPhone(),
                reservation.getRestaurant().getName(),
                reservation.getTable().getTableNumber(),
                reservation.getCreatedAt()
        );
    }
}
