package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Table;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {
    
    private static final String RESERVATION_NOT_FOUND = "Reservation not found with ID: ";
    private static final String CANNOT_CANCEL_COMPLETED = "Cannot cancel a completed reservation";
    private static final String CANNOT_CANCEL_ALREADY_CANCELLED = "Reservation is already cancelled";
    private static final int TIME_SLOT_DURATION_HOURS = 2;
    
    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    
    public ReservationService(
        ReservationRepository reservationRepository,
        TableRepository tableRepository,
        CustomerService customerService,
        RestaurantService restaurantService
    ) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }
    
    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationTime(request.reservationTime());
        
        Table table = findTableById(request.tableId());
        Customer customer = customerService.findCustomerById(request.customerId());
        
        validateCapacity(table, request.numberOfGuests());
        validateOpeningHours(table, request.reservationTime());
        checkForDoubleBooking(table, request.reservationTime());
        
        Reservation reservation = new Reservation(
            request.reservationTime(),
            request.numberOfGuests(),
            table,
            customer
        );
        
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return mapToResponse(reservation);
    }
    
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservationById(id);
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(CANNOT_CANCEL_COMPLETED);
        }
        
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException(CANNOT_CANCEL_ALREADY_CANCELLED);
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.findCustomerById(customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(RESERVATION_NOT_FOUND + id));
    }
    
    private void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation time must be in the future");
        }
    }
    
    private Table findTableById(Long tableId) {
        return tableRepository.findById(tableId)
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }
    
    private void validateCapacity(Table table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                "Number of guests (" + numberOfGuests + ") exceeds table capacity (" + table.getCapacity() + ")"
            );
        }
    }
    
    private void validateOpeningHours(Table table, LocalDateTime reservationTime) {
        var restaurant = restaurantService.findRestaurantById(table.getRestaurant().getId());
        LocalTime reservationTimeOnly = reservationTime.toLocalTime();
        
        if (reservationTimeOnly.isBefore(restaurant.getOpeningTime()) ||
            reservationTimeOnly.isAfter(restaurant.getClosingTime().minusHours(TIME_SLOT_DURATION_HOURS))) {
            throw new ValidationException(
                "Reservation time must be within restaurant opening hours: " +
                restaurant.getOpeningTime() + " - " + restaurant.getClosingTime()
            );
        }
    }
    
    private void checkForDoubleBooking(Table table, LocalDateTime reservationTime) {
        LocalDateTime slotStart = reservationTime;
        LocalDateTime slotEnd = reservationTime.plusHours(TIME_SLOT_DURATION_HOURS);
        
        List<ReservationStatus> activeStatuses = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
        );
        
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
            table.getId(),
            activeStatuses,
            slotStart,
            slotEnd
        );
        
        if (!conflicts.isEmpty()) {
            throw new ConflictException(
                "Table is already booked for this time slot"
            );
        }
    }
    
    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getReservationTime(),
            reservation.getNumberOfGuests(),
            reservation.getStatus(),
            reservation.getTable().getId(),
            reservation.getTable().getTableNumber(),
            reservation.getTable().getRestaurant().getId(),
            reservation.getTable().getRestaurant().getName(),
            reservation.getCustomer().getId(),
            reservation.getCustomer().getName()
        );
    }
}

