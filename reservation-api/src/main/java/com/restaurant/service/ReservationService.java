package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    private static final int TIME_SLOT_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerService customerService;

    public ReservationService(ReservationRepository reservationRepository,
                              TableRepository tableRepository,
                              CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerService = customerService;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table", request.getTableId()));

        Customer customer = customerService.getCustomerEntity(request.getCustomerId());
        Restaurant restaurant = table.getRestaurant();

        validateReservationRequest(request, table, restaurant);

        Reservation reservation = new Reservation();
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationDate(request.getReservationDate());
        reservation.setTimeSlot(request.getTimeSlot());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(saved);
    }

    private void validateReservationRequest(CreateReservationRequest request,
                                            RestaurantTable table,
                                            Restaurant restaurant) {
        validateNotInPast(request.getReservationDate(), request.getTimeSlot());
        validateCapacity(request.getNumberOfGuests(), table.getCapacity());
        validateOpeningHours(request.getTimeSlot(), restaurant);
        validateNoDoubleBooking(request.getTableId(), request.getReservationDate(), 
                               request.getTimeSlot());
    }

    private void validateNotInPast(LocalDate date, LocalTime time) {
        LocalDateTime requestedDateTime = LocalDateTime.of(date, time);
        if (requestedDateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot make reservation for past date/time");
        }
    }

    private void validateCapacity(int guests, int capacity) {
        if (guests > capacity) {
            throw new ValidationException(
                    String.format("Number of guests (%d) exceeds table capacity (%d)", 
                                  guests, capacity));
        }
    }

    private void validateOpeningHours(LocalTime timeSlot, Restaurant restaurant) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        LocalTime lastValidSlot = closing.minusHours(TIME_SLOT_DURATION_HOURS);

        if (timeSlot.isBefore(opening) || timeSlot.isAfter(lastValidSlot)) {
            throw new ValidationException(
                    String.format("Time slot %s is outside restaurant hours (%s - %s)",
                                  timeSlot, opening, closing));
        }
    }

    private void validateNoDoubleBooking(Long tableId, LocalDate date, LocalTime timeSlot) {
        List<ReservationStatus> activeStatuses = Arrays.asList(
                ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                tableId, date, timeSlot, activeStatuses);

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return ReservationResponse.fromEntity(reservation);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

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

    @Transactional(readOnly = true)
    public List<ReservationResponse> findByCustomerId(Long customerId) {
        customerService.getCustomerEntity(customerId);
        return reservationRepository.findByCustomerIdOrderByReservationDateDesc(customerId)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }
}
