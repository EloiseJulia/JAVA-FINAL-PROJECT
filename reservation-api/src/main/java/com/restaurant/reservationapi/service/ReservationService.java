package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantTableRepository;
import com.restaurant.reservationapi.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.reservationapi.constants.ReservationConstants.RESERVATION_DURATION_HOURS;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerService customerService;

    @Transactional
    public ReservationResponse createReservation(
            CreateReservationRequest request) {
        RestaurantTable table = findTableOrThrow(request.getTableId());
        
        if (!table.getRestaurant().getId().equals(request.getRestaurantId())) {
            throw new ValidationException(
                "Table " + request.getTableId() + 
                " does not belong to restaurant " + request.getRestaurantId());
        }

        Customer customer = customerService.findCustomerOrThrow(
                request.getCustomerId());

        validateReservationTime(request.getReservationTime());
        validateOpeningHours(table, request.getReservationTime());
        validateCapacity(table, request.getNumberOfGuests());
        checkForConflicts(table.getId(), request.getReservationTime());

        Reservation reservation = new Reservation();
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationOrThrow(id);
        
        // Check ownership or Admin
        checkOwnershipOrAdmin(reservation);
        
        return mapToResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        Customer customer = customerService.findCustomerOrThrow(customerId);
        
        // Check ownership or Admin
        checkOwnershipOrAdmin(customer);
        
        return reservationRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = findReservationOrThrow(id);

        // Check ownership or Admin
        checkOwnershipOrAdmin(reservation);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException(
                    "Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(
                    "Cannot cancel a completed reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    @Transactional
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = findReservationOrThrow(id);
        
        // 权限检查：只有预订所有者或管理员可以完成预订
        checkOwnershipOrAdmin(reservation);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException(
                    "Cannot complete a cancelled reservation");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(
                    "Reservation is already completed");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, CreateReservationRequest request) {
        Reservation reservation = findReservationOrThrow(id);
        checkOwnershipOrAdmin(reservation);
        validateReservationCanBeUpdated(reservation);

        boolean tableChanged = handleTableOrTimeChange(reservation, request, id);
        handleGuestCountChange(reservation, request, tableChanged);

        return saveAndReturnResponse(reservation);
    }

    private void validateReservationCanBeUpdated(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED || 
            reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(
                    "Cannot update a cancelled or completed reservation");
        }
    }

    private boolean handleTableOrTimeChange(
            Reservation reservation, 
            CreateReservationRequest request, 
            Long reservationId) {
        boolean timeChanged = !reservation.getReservationTime()
                .equals(request.getReservationTime());
        boolean tableChanged = !reservation.getTable().getId()
                .equals(request.getTableId());

        if (timeChanged || tableChanged) {
            RestaurantTable table = tableChanged 
                    ? findTableOrThrow(request.getTableId()) 
                    : reservation.getTable();
            
            validateTableBelongsToRestaurant(table, request, tableChanged);
            validateReservationTime(request.getReservationTime());
            validateOpeningHours(table, request.getReservationTime());
            checkForConflictsExcludingId(table.getId(), 
                    request.getReservationTime(), reservationId);
            
            reservation.setTable(table);
            reservation.setReservationTime(request.getReservationTime());
        }
        return tableChanged;
    }

    private void validateTableBelongsToRestaurant(
            RestaurantTable table, 
            CreateReservationRequest request,
            boolean tableChanged) {
        if (tableChanged && !table.getRestaurant().getId()
                .equals(request.getRestaurantId())) {
            throw new ValidationException(
                    "Table " + request.getTableId() + 
                    " does not belong to restaurant " + request.getRestaurantId());
        }
    }

    private void handleGuestCountChange(
            Reservation reservation, 
            CreateReservationRequest request, 
            boolean tableChanged) {
        boolean guestCountChanged = !reservation.getNumberOfGuests()
                .equals(request.getNumberOfGuests());
        
        if (guestCountChanged || tableChanged) {
            validateCapacity(reservation.getTable(), request.getNumberOfGuests());
            reservation.setNumberOfGuests(request.getNumberOfGuests());
        }
    }

    private ReservationResponse saveAndReturnResponse(Reservation reservation) {
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    private void checkOwnershipOrAdmin(Reservation reservation) {
        checkOwnershipOrAdmin(reservation.getCustomer());
    }

    private void checkOwnershipOrAdmin(Customer customer) {
        SecurityUtils.requireAuthentication();

        if (SecurityUtils.isAdmin()) {
            return;
        }

        String currentUsername = SecurityUtils.getCurrentUsername();
        if (customer.getUser() == null || 
            !customer.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException(
                    "Access denied: You can only access your own reservations");
        }
    }

    private void checkForConflictsExcludingId(
            Long tableId,
            LocalDateTime reservationTime,
            Long excludeId) {
        LocalDateTime startTime = reservationTime;
        LocalDateTime endTime = reservationTime
                .plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository
                .findConflictingReservationsExcludingId(tableId, startTime, endTime, excludeId);

        if (!conflicts.isEmpty()) {
            throw new ConflictException(
                    "Table is already booked for this time slot");
        }
    }

    private void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException(
                    "Cannot book reservations in the past");
        }
    }

    private void validateOpeningHours(
            RestaurantTable table,
            LocalDateTime reservationTime) {
        Restaurant restaurant = table.getRestaurant();
        LocalTime reservationStartTime = reservationTime.toLocalTime();
        
        // Calculate the end time for the reservation
        LocalDateTime reservationEndDateTime = reservationTime
                .plusHours(RESERVATION_DURATION_HOURS);
        LocalTime reservationEndTime = reservationEndDateTime.toLocalTime();

        // Check if reservation starts before opening
        if (reservationStartTime.isBefore(restaurant.getOpeningTime())) {
            throw new ValidationException(
                    "Reservation cannot start before opening time (" +
                            restaurant.getOpeningTime() + ")");
        }

        // Check if reservation would span across midnight (next day)
        // If end time is before start time, it means we crossed midnight
        if (reservationEndTime.isBefore(reservationStartTime)) {
            throw new ValidationException(
                    "Reservation duration would extend past midnight. " +
                            "Reservations must be completed on the same day.");
        }

        // Check if reservation ends after closing
        if (reservationEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(
                    "Reservation would end at " + reservationEndTime +
                            " which is after closing time (" +
                            restaurant.getClosingTime() + "). " +
                            "Last reservation must start at least " +
                            RESERVATION_DURATION_HOURS + " hours before closing.");
        }
    }

    private void validateCapacity(
            RestaurantTable table,
            Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                    "Number of guests (" + numberOfGuests +
                            ") exceeds table capacity (" + table.getCapacity() + ")");
        }
    }

    private void checkForConflicts(
            Long tableId,
            LocalDateTime reservationTime) {
        LocalDateTime startTime = reservationTime;
        LocalDateTime endTime = reservationTime
                .plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository
                .findConflictingReservations(tableId, startTime, endTime);

        if (!conflicts.isEmpty()) {
            throw new ConflictException(
                    "Table is already booked for this time slot");
        }
    }

    private RestaurantTable findTableOrThrow(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Table not found with id: " + id));
    }

    private Reservation findReservationOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id));
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        RestaurantTable table = reservation.getTable();
        Restaurant restaurant = table.getRestaurant();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                table.getId(),
                table.getTableNumber(),
                restaurant.getId(),
                restaurant.getName(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getFirstName() + " " +
                        reservation.getCustomer().getLastName());
    }
}
