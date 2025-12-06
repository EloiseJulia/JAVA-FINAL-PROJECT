package com.restaurant.service;

import com.restaurant.dto.CreateReservationRequest;
import com.restaurant.dto.ReservationResponse;
import com.restaurant.dto.UpdateReservationRequest;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Service for managing reservations with business rules enforcement.
 */
@Service
@Transactional
@SuppressWarnings({"DataFlowIssue", "null"})
public class ReservationService {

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
        Long customerId = Objects.requireNonNull(request.getCustomerId(), "Customer ID is required");
        Long tableId = Objects.requireNonNull(request.getTableId(), "Table ID is required");

        Customer customer = findCustomer(customerId);
        RestaurantTable table = findTable(tableId);

        validateDateTime(request.getReservationDate(), request.getReservationTime());
        validateOpeningHours(table, request.getReservationTime());
        validateCapacity(table, request.getNumberOfGuests());
        validateConflict(table.getId(), request.getReservationDate(), request.getReservationTime(), null);

        Reservation reservation = new Reservation(
                customer,
                table,
                request.getReservationDate(),
                request.getReservationTime(),
                request.getNumberOfGuests()
        );
        reservation.setSpecialRequests(request.getSpecialRequests());

        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(Objects.requireNonNull(saved));
    }

    public ReservationResponse getReservation(Long id) {
        return ReservationResponse.fromEntity(findReservation(id));
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        Reservation reservation = findReservation(id);
        UpdateContext context = extractUpdateContext(reservation, request);
        
        validateUpdateRequest(context, reservation.getId());
        applyUpdates(reservation, request, context.table(), context.date(), context.time(), context.guests());
        
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(Objects.requireNonNull(saved));
    }
    
    private UpdateContext extractUpdateContext(Reservation reservation, UpdateReservationRequest request) {
        LocalDate date = request.getReservationDate() != null
                ? request.getReservationDate() : reservation.getReservationDate();
        LocalTime time = request.getReservationTime() != null
                ? request.getReservationTime() : reservation.getReservationTime();
        RestaurantTable table = request.getTableId() != null
                ? findTable(request.getTableId()) : reservation.getTable();
        int guests = request.getNumberOfGuests() != null
                ? request.getNumberOfGuests() : reservation.getNumberOfGuests();
        
        return new UpdateContext(date, time, table, guests);
    }
    
    private void validateUpdateRequest(UpdateContext context, Long reservationId) {
        validateDateTime(context.date(), context.time());
        validateOpeningHours(context.table(), context.time());
        validateCapacity(context.table(), context.guests());
        validateConflict(context.table().getId(), context.date(), context.time(), reservationId);
    }
    
    private record UpdateContext(LocalDate date, LocalTime time, RestaurantTable table, int guests) {}

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only PENDING reservations can be confirmed");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(Objects.requireNonNull(saved));
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservation(id);
        ReservationStatus status = reservation.getStatus();
        if (status != ReservationStatus.PENDING && status != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(Objects.requireNonNull(saved));
    }

    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be completed");
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(Objects.requireNonNull(saved));
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    public List<ReservationResponse> getReservationsByCustomer(Long customerId) {
        Objects.requireNonNull(customerId, "Customer id is required");
        findCustomer(customerId); // Validate customer exists
        return reservationRepository.findByCustomerIdOrderByReservationDateDescReservationTimeDesc(customerId)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    private void validateDateTime(LocalDate date, LocalTime time) {
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book a past time slot");
        }
    }

    @SuppressWarnings({"ConstantConditions", "DataFlowIssue"})
    private void validateOpeningHours(RestaurantTable table, LocalTime time) {
        var tableRestaurant = Objects.requireNonNull(table.getRestaurant(), "Table is not linked to a restaurant");
        Long restaurantId = Objects.requireNonNull(tableRestaurant.getId(), "Restaurant id is required");
        var restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", tableRestaurant.getId()));
        if (time.isBefore(restaurant.getOpeningTime()) || !time.isBefore(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time is outside opening hours");
        }
    }

    private void validateCapacity(RestaurantTable table, int guests) {
        if (guests > table.getCapacity()) {
            throw new ValidationException("Number of guests exceeds table capacity");
        }
    }

    private void validateConflict(Long tableId, LocalDate date, LocalTime time, Long excludeId) {
        boolean conflict = excludeId == null
                ? reservationRepository.existsConflictingActiveReservation(tableId, date, time)
                : reservationRepository.existsConflictingActiveReservationExcluding(tableId, date, time, excludeId);
        if (conflict) {
            throw new ConflictException("This time slot is already booked for the table");
        }
    }

    @SuppressWarnings("DataFlowIssue")
    private Reservation findReservation(Long id) {
        Objects.requireNonNull(id, "Reservation id is required");
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return Objects.requireNonNull(reservation);
    }

    @SuppressWarnings("DataFlowIssue")
    private Customer findCustomer(Long id) {
        Objects.requireNonNull(id, "Customer id is required");
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return Objects.requireNonNull(customer);
    }

    @SuppressWarnings("DataFlowIssue")
    private RestaurantTable findTable(Long id) {
        Objects.requireNonNull(id, "Table id is required");
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
        return Objects.requireNonNull(table);
    }

    private void applyUpdates(Reservation reservation, UpdateReservationRequest request,
                              RestaurantTable table, LocalDate date, LocalTime time, int guests) {
        reservation.setTable(table);
        reservation.setReservationDate(date);
        reservation.setReservationTime(time);
        reservation.setNumberOfGuests(guests);

        if (request.getStatus() != null) {
            applyStatusTransition(reservation, request.getStatus());
        }
        if (request.getSpecialRequests() != null) {
            reservation.setSpecialRequests(request.getSpecialRequests());
        }
    }

    private void applyStatusTransition(Reservation reservation, ReservationStatus targetStatus) {
        ReservationStatus current = reservation.getStatus();
        if (current == targetStatus) {
            return;
        }
        if (targetStatus == ReservationStatus.CANCELLED &&
                (current == ReservationStatus.PENDING || current == ReservationStatus.CONFIRMED)) {
            reservation.setStatus(ReservationStatus.CANCELLED);
            return;
        }
        if (targetStatus == ReservationStatus.CONFIRMED && current == ReservationStatus.PENDING) {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            return;
        }
        if (targetStatus == ReservationStatus.COMPLETED && current == ReservationStatus.CONFIRMED) {
            reservation.setStatus(ReservationStatus.COMPLETED);
            return;
        }
        throw new ConflictException("Invalid status transition");
    }
}


