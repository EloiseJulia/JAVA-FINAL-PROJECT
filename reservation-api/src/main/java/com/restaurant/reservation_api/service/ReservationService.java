package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.security.SecurityUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.reservation_api.model.ReservationStatus.CANCELLED;
import static com.restaurant.reservation_api.model.ReservationStatus.COMPLETED;
import static com.restaurant.reservation_api.model.ReservationStatus.CONFIRMED;
import static com.restaurant.reservation_api.model.ReservationStatus.NO_SHOW;
import static com.restaurant.reservation_api.model.ReservationStatus.PENDING;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final SecurityUtils securityUtils;

    public ReservationService(ReservationRepository reservationRepository, RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository, SecurityUtils securityUtils) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.securityUtils = securityUtils;
    }

    // 常量：预订默认时长（2小时）
    private static final int RESERVATION_DURATION_HOURS = 2;

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        ensureCustomerOwnership(customer.getId());

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));

        Restaurant restaurant = table.getRestaurant();

        validateAllBusinessRules(request, table, restaurant);

        checkDoubleBooking(table, request.getDate(), request.getTime());

        Reservation reservation = mapRequestToEntity(request, customer, table);
        reservation.setStatus(PENDING);

        Reservation savedReservation = reservationRepository.save(reservation);

        return mapEntityToResponse(savedReservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationDetails(Long id) {
        Reservation reservation = getReservationById(id);
        Long restaurantId = reservation.getTable().getRestaurant().getId();
        ensureRestaurantAccess(restaurantId);
        // Also check customer ownership for USER role
        if (!securityUtils.hasRole(RoleName.ADMIN) && !securityUtils.hasRole(RoleName.MANAGER)) {
            ensureCustomerOwnership(reservation.getCustomer().getId());
        }
        return mapEntityToResponse(reservation);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        Long restaurantId = reservation.getTable().getRestaurant().getId();
        ensureRestaurantAccess(restaurantId);
        // Also check customer ownership for USER role
        if (!securityUtils.hasRole(RoleName.ADMIN) && !securityUtils.hasRole(RoleName.MANAGER)) {
            ensureCustomerOwnership(reservation.getCustomer().getId());
        }
        validateCancellationStatus(reservation);

        reservation.setStatus(CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);

        return mapEntityToResponse(cancelledReservation);
    }

    @Transactional
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = getReservationById(id);
        Long restaurantId = reservation.getTable().getRestaurant().getId();
        ensureRestaurantAccess(restaurantId);
        if (reservation.getStatus() != PENDING) {
            throw new ConflictException(
                    "Only PENDING reservations can be confirmed. Current status: " + reservation.getStatus());
        }
        reservation.setStatus(CONFIRMED);
        return mapEntityToResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = getReservationById(id);
        Long restaurantId = reservation.getTable().getRestaurant().getId();
        ensureRestaurantAccess(restaurantId);
        if (reservation.getStatus() != CONFIRMED) {
            throw new ConflictException(
                    "Only CONFIRMED reservations can be completed. Current status: " + reservation.getStatus());
        }
        reservation.setStatus(COMPLETED);
        return mapEntityToResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse markNoShow(Long id) {
        Reservation reservation = getReservationById(id);
        Long restaurantId = reservation.getTable().getRestaurant().getId();
        ensureRestaurantAccess(restaurantId);
        if (reservation.getStatus() != CONFIRMED) {
            throw new ConflictException(
                    "Only CONFIRMED reservations can be marked as no-show. Current status: " + reservation.getStatus());
        }
        reservation.setStatus(NO_SHOW);
        return mapEntityToResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservationHistory(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        // For USER role, check customer ownership
        // For MANAGER/ADMIN, they can access via restaurant ownership (filtered in controller/service)
        if (!securityUtils.hasRole(RoleName.ADMIN) && !securityUtils.hasRole(RoleName.MANAGER)) {
            ensureCustomerOwnership(customerId);
        }
        // For MANAGER, filter by their restaurant
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            Long managerRestaurantId = securityUtils.getCurrentRestaurantId()
                    .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
            return reservationRepository.findByCustomerId(customerId).stream()
                    .filter(reservation -> reservation.getTable().getRestaurant().getId().equals(managerRestaurantId))
                    .map(this::mapEntityToResponse)
                    .collect(Collectors.toList());
        }
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }

    private Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private void validateAllBusinessRules(CreateReservationRequest request, RestaurantTable table,
            Restaurant restaurant) {
        checkPastReservation(request.getDate(), request.getTime());
        checkCapacity(request.getNumGuests(), table.getCapacity());
        checkOpeningHours(request.getTime(), restaurant);
    }

    private void checkPastReservation(LocalDate date, LocalTime time) {
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book a reservation for a date or time in the past.");
        }
    }

    private void checkCapacity(int numGuests, int tableCapacity) {
        if (numGuests > tableCapacity) {
            throw new ValidationException(String.format(
                    "Party size (%d) exceeds the table capacity (%d).", numGuests, tableCapacity));
        }
    }

    private void checkOpeningHours(LocalTime time, Restaurant restaurant) {
        LocalTime requestedEndTime = time.plusHours(RESERVATION_DURATION_HOURS);
        LocalTime closingTime = restaurant.getCloseTime();
        LocalTime openingTime = restaurant.getOpenTime();

        if (time.isBefore(openingTime) || requestedEndTime.isAfter(closingTime)) {
            throw new ValidationException(String.format(
                    "Reservation time (%s) is outside of restaurant operating hours (%s - %s).",
                    time, openingTime, closingTime));
        }
    }

    private void checkDoubleBooking(RestaurantTable table, LocalDate date, LocalTime requestedStartTime) {
        LocalTime requestedEndTime = requestedStartTime.plusHours(RESERVATION_DURATION_HOURS);

        List<ReservationStatus> activeStatuses = List.of(PENDING, CONFIRMED);
        List<Reservation> existingReservations = reservationRepository
                .findByTableIdAndDateAndStatusIn(table.getId(), date, activeStatuses);

        for (Reservation existing : existingReservations) {
            LocalTime existingStart = existing.getTime();
            LocalTime existingEnd = existingStart.plusHours(RESERVATION_DURATION_HOURS);

            if (requestedStartTime.isBefore(existingEnd) && requestedEndTime.isAfter(existingStart)) {
                throw new ConflictException("The selected table is already booked for this time slot.");
            }
        }
    }

    private void validateCancellationStatus(Reservation reservation) {
        ReservationStatus status = reservation.getStatus();
        if (status != PENDING && status != CONFIRMED) {
            throw new ConflictException(
                    "Only PENDING or CONFIRMED reservations can be cancelled. Current status: " + status);
        }
    }

    private void ensureRestaurantAccess(Long restaurantId) {
        if (securityUtils.hasRole(RoleName.ADMIN)) {
            return; // Admin can access all restaurants
        }
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            Long currentRestaurantId = securityUtils.getCurrentRestaurantId()
                    .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
            if (!restaurantId.equals(currentRestaurantId)) {
                throw new AccessDeniedException("Manager can only access reservations from their assigned restaurant.");
            }
            return; // Manager has access to their restaurant
        }
        // For USER role, they access via customer ownership, not restaurant
    }

    private void ensureCustomerOwnership(Long customerId) {
        if (securityUtils.hasRole(RoleName.ADMIN)) {
            return; // Admin can access all
        }
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            // Manager access is checked via restaurant ownership, not customer
            // This method is not used for manager checks
            return;
        }
        // For USER role, check customer ownership
        Long currentCustomerId = securityUtils.getCurrentCustomerId()
                .orElseThrow(() -> new AccessDeniedException("Current user is not linked to a customer profile."));
        if (!customerId.equals(currentCustomerId)) {
            throw new AccessDeniedException("You can only access your own reservations.");
        }
    }

    private Reservation mapRequestToEntity(CreateReservationRequest request, Customer customer, RestaurantTable table) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(request.getDate());
        reservation.setTime(request.getTime());
        reservation.setNumGuests(request.getNumGuests());
        return reservation;
    }

    private ReservationResponse mapEntityToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setRestaurantId(reservation.getTable().getRestaurant().getId());
        response.setTableId(reservation.getTable().getId());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setDate(reservation.getDate());
        response.setTime(reservation.getTime());

        response.setNumGuests(reservation.getNumGuests());

        response.setStatus(reservation.getStatus());
        return response;
    }
}