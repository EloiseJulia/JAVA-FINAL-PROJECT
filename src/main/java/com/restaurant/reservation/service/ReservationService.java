package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateReservationRequest;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    private static final int RESERVATION_DURATION_HOURS = 2;

    public ReservationService(ReservationRepository reservationRepository, 
                            CustomerRepository customerRepository, 
                            RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. Fetch dependencies
        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));
        
        RestaurantTable table = tableRepository.findById(request.getTableId())
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));

        // 2. Business Logic Validation
        validateReservation(request, table);

        // 3. Create and save
        Reservation reservation = new Reservation(
            request.getReservationDateTime(),
            request.getGuestCount(),
            customer,
            table
        );

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return mapToReservationResponse(reservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.PENDING || reservation.getStatus() == ReservationStatus.CONFIRMED) {
            reservation.setStatus(ReservationStatus.CANCELLED);
            reservationRepository.save(reservation);
        } else {
            throw new ConflictException("Cannot cancel reservation with status: " + reservation.getStatus());
        }
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        
        return reservationRepository.findByCustomerId(customerId).stream()
            .map(this::mapToReservationResponse)
            .collect(Collectors.toList());
    }

    private void validateReservation(CreateReservationRequest request, RestaurantTable table) {
        // Rule: Cannot book in the past
        if (request.getReservationDateTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation time cannot be in the past");
        }

        // Rule: Capacity check
        if (request.getGuestCount() > table.getCapacity()) {
            throw new ValidationException("Guest count exceeds table capacity (" + table.getCapacity() + ")");
        }

        // Rule: Opening hours check
        Restaurant restaurant = table.getRestaurant();
        LocalTime requestTime = request.getReservationDateTime().toLocalTime();
        LocalTime requestEndTime = requestTime.plusHours(RESERVATION_DURATION_HOURS);
        
        if (requestTime.isBefore(restaurant.getOpeningTime()) || 
            requestEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time is outside opening hours (" + 
                restaurant.getOpeningTime() + " - " + restaurant.getClosingTime() + ")");
        }

        // Rule: Double booking check (conflict detection)
        // Check if any existing reservation starts in the conflicting time window
        // Range: (requestStart - 2h) to (requestStart + 2h)
        // If any reservation starts in this range, it overlaps with our new 2h slot
        LocalDateTime checkStart = request.getReservationDateTime().minusHours(RESERVATION_DURATION_HOURS);
        LocalDateTime checkEnd = request.getReservationDateTime().plusHours(RESERVATION_DURATION_HOURS);
        
        List<Reservation> conflicts = reservationRepository.findOverlappingReservations(
            table.getId(), 
            checkEnd,
            checkStart
        );

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for the selected time slot");
        }
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDateTime(reservation.getReservationDateTime());
        response.setGuestCount(reservation.getGuestCount());
        response.setStatus(reservation.getStatus());
        response.setCustomerName(reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setTableNumber(reservation.getTable().getTableNumber());
        return response;
    }
}
