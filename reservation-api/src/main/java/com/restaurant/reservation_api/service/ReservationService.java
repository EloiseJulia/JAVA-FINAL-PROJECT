package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;
    private static final int CONFLICT_CHECK_BUFFER_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    //1
    @Transactional
    public Reservation createReservation(CreateReservationRequest request) {
        Customer customer = validateAndGetCustomer(request.getCustomerId());
        RestaurantTable table = validateAndGetTable(request.getTableId());

        validateCapacity(request.getGuestCount(), table);
        validateOpeningHours(request.getDateTime(), table.getRestaurant());
        validateNoConflict(request.getTableId(), request.getDateTime());

        return saveReservation(customer, table, request);
    }

    //Get appointment details
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
    }

    // 3
    @Transactional
    public Reservation confirmReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessException("Only PENDING reservations can be confirmed.");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(reservation);
    }

    // 4
    @Transactional
    public Reservation completeReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Only CONFIRMED reservations can be completed.");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        return reservationRepository.save(reservation);
    }

    // 5. delete
    @Transactional
    public Reservation cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation is already cancelled.");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel a completed reservation.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    // Get customer history
    public List<Reservation> getCustomerReservations(Long customerId) {
        customerRepository.findById(Objects.requireNonNull(customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        return reservationRepository.findByCustomerId(customerId);
    }

    private Customer validateAndGetCustomer(Long customerId) {
        return customerRepository.findById(Objects.requireNonNull(customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
    }

    private RestaurantTable validateAndGetTable(Long tableId) {
        return tableRepository.findById(Objects.requireNonNull(tableId))
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }

    private void validateCapacity(Integer guestCount, RestaurantTable table) {
        if (guestCount > table.getCapacity()) {
            throw new BusinessException("Table capacity exceeded. Max capacity is " + table.getCapacity());
        }
    }

    private void validateOpeningHours(LocalDateTime dateTime, Restaurant restaurant) {
        var requestTime = dateTime.toLocalTime();
        if (requestTime.isBefore(restaurant.getOpenTime()) || requestTime.isAfter(restaurant.getCloseTime())) {
            throw new BusinessException("Restaurant is closed at this time. Open: "
                    + restaurant.getOpenTime() + " - " + restaurant.getCloseTime());
        }
    }

    private void validateNoConflict(Long tableId, LocalDateTime dateTime) {
        LocalDateTime start = dateTime;
        LocalDateTime end = dateTime.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                tableId, 
                start.minusHours(CONFLICT_CHECK_BUFFER_HOURS), 
                end, 
                ReservationStatus.CANCELLED
        );

        if (!conflicts.isEmpty()) {
            throw new BusinessException("This table is already booked for the selected time slot (Overlap detected).");
        }
    }

    private Reservation saveReservation(Customer customer, RestaurantTable table, CreateReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDateTime(request.getDateTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }
}