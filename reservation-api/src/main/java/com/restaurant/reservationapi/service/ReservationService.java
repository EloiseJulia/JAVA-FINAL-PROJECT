package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.config.AppConstraints;
import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private DtoConverter dtoConverter;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);

        Customer customer = findCustomerById(request.getCustomerId());
        DiningTable table = findTableById(request.getTableId());
        validateBusinessRules(request, table);

        Reservation reservation = createReservationFromRequest(request, customer, table);
        Reservation savedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(savedReservation);
    }

    public ReservationResponse confirmReservation(Long reservationId) {
        Reservation reservation = findReservationById(reservationId);
        validateReservationForConfirmation(reservation);

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(updatedReservation);
    }

    public ReservationResponse completeReservation(Long reservationId) {
        Reservation reservation = findReservationById(reservationId);
        validateReservationForCompletion(reservation);

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(updatedReservation);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = findReservationById(reservationId);
        validateCancellation(reservation);

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(updatedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return dtoConverter.toReservationResponse(reservation);
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllOrderByReservationTimeDesc().stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getTableReservations(Long tableId) {
        validateTableExists(tableId);
        return reservationRepository.findByTableIdOrderByReservationTimeDesc(tableId).stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        validateCustomerExists(customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatusOrderByReservationTimeAsc(status).stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<Reservation> findConflictingReservations(Long tableId, LocalDateTime startTime,
                                                         LocalDateTime endTime, List<ReservationStatus> statuses) {
        return reservationRepository.findConflictingReservations(tableId, startTime, endTime, statuses);
    }

    public List<Reservation> findReservationsWithinTimeRange(Long tableId, LocalDateTime startTime,
                                                             LocalDateTime endTime, List<ReservationStatus> statuses) {
        return reservationRepository.findReservationsWithinTimeRange(tableId, startTime, endTime, statuses);
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot create a reservation in the past.");
        }
    }

    private Customer findCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found, ID: " + customerId));
    }

    private DiningTable findTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found, ID: " + tableId));
    }

    private void validateBusinessRules(CreateReservationRequest request, DiningTable table) {
        validateCapacity(request, table);
        validateOpeningHours(request, table);
        validateTimeConflict(request, table);
    }

    private void validateCapacity(CreateReservationRequest request, DiningTable table) {
        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new ConflictException("Guest count exceeds table capacity. Table capacity: " + table.getCapacity());
        }
    }

    private void validateOpeningHours(CreateReservationRequest request, DiningTable table) {
        Restaurant restaurant = table.getRestaurant();
        LocalTime reservationTime = request.getReservationTime().toLocalTime();
        LocalTime reservationEndTime = reservationTime.plusHours(AppConstraints.RESERVATION_DURATION_HOURS);

        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException("Reservation time is outside restaurant operating hours. Hours: " +
                    restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }
    }

    private void validateTimeConflict(CreateReservationRequest request, DiningTable table) {
        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(AppConstraints.RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = findConflictingReservations(
                table.getId(), startTime, endTime,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));

        if (!conflicts.isEmpty()) {
            throw new ConflictException("This table is already booked for the selected time slot.");
        }
    }

    private Reservation createReservationFromRequest(CreateReservationRequest request,
                                                     Customer customer, DiningTable table) {
        Reservation reservation = new Reservation(
                request.getReservationTime(),
                request.getNumberOfGuests(),
                customer,
                table
        );
        reservation.setStatus(ReservationStatus.PENDING);
        return reservation;
    }

    private Reservation findReservationById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found, ID: " + reservationId));
    }

    private void validateReservationForConfirmation(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only PENDING reservations can be confirmed. Current status: " + reservation.getStatus());
        }
    }

    private void validateReservationForCompletion(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be completed. Current status: " + reservation.getStatus());
        }
    }

    private void validateCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled.");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Completed reservations cannot be cancelled.");
        }
    }

    private void validateTableExists(Long tableId) {
        if (!tableRepository.existsById(tableId)) {
            throw new ResourceNotFoundException("Dining table not found, ID: " + tableId);
        }
    }

    private void validateCustomerExists(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found, ID: " + customerId);
        }
    }
}