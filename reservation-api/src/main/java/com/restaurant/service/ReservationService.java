package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.CheckAvailabilityRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.*;
import com.restaurant.model.entity.Customer;
import com.restaurant.model.entity.Reservation;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    // Configuration constants
    private static final int RESERVATION_DURATION_HOURS = 2;
    private static final int MAX_ADVANCE_BOOKING_DAYS = 30;
    private static final int MIN_CANCELLATION_HOURS = 1;
    private static final int TIME_SLOT_INTERVAL_MINUTES = 30;
    
    // Error message constants
    private static final String ERROR_CUSTOMER_ID_REQUIRED = "Customer ID is required";
    private static final String ERROR_TABLE_ID_REQUIRED = "Table ID is required";
    private static final String ERROR_DATE_TIME_REQUIRED = "Reservation date and time are required";
    private static final String ERROR_NUMBER_OF_GUESTS_POSITIVE = "Number of guests must be positive";
    private static final String ERROR_RESERVATION_PAST_DATE = "Cannot make reservation for past date/time";
    private static final String ERROR_MAX_ADVANCE_BOOKING = "Reservations can only be made up to " + MAX_ADVANCE_BOOKING_DAYS + " days in advance";
    private static final String ERROR_OUTSIDE_RESTAURANT_HOURS = "Reservation time %s is outside restaurant hours (%s - %s)";
    private static final String ERROR_BEFORE_OPENING = "Reservation time is before restaurant opening";
    private static final String ERROR_AFTER_CLOSING = "Reservation extends past restaurant closing time";
    private static final String ERROR_TABLE_CAPACITY_EXCEEDED = "Table capacity is %d guests, but requested %d";
    private static final String ERROR_TABLE_ALREADY_BOOKED = "Table is already booked for this time slot";
    private static final String ERROR_RESERVATION_ALREADY_CANCELLED = "Reservation is already cancelled";
    private static final String ERROR_CANNOT_CANCEL_COMPLETED = "Cannot cancel a completed reservation";
    private static final String ERROR_CANCEL_WITHIN_HOUR = "Cannot cancel within " + MIN_CANCELLATION_HOURS + " hour of reservation time";
    private static final String ERROR_ONLY_PENDING_CAN_BE_CONFIRMED = "Only pending reservations can be confirmed";
    private static final String ERROR_ONLY_CONFIRMED_CAN_BE_COMPLETED = "Only confirmed reservations can be completed";
    private static final String ERROR_CANNOT_COMPLETE_FUTURE_RESERVATION = "Cannot complete a future reservation";
    private static final String ERROR_CUSTOMER_NOT_FOUND = "Customer";
    private static final String ERROR_TABLE_NOT_FOUND = "Table";
    private static final String ERROR_RESERVATION_NOT_FOUND = "Reservation";
    private static final String ERROR_RESTAURANT_NOT_FOUND = "Restaurant";
    private static final String ERROR_RESERVATION_CANNOT_BE_NULL = "Reservation cannot be null";
    private static final String ERROR_RESERVATION_CUSTOMER_CANNOT_BE_NULL = "Reservation customer cannot be null";
    private static final String ERROR_RESERVATION_TABLE_CANNOT_BE_NULL = "Reservation table cannot be null";
    private static final String ERROR_TABLE_RESTAURANT_CANNOT_BE_NULL = "Table restaurant cannot be null";
    private static final String DEFAULT_CANCELLATION_REASON = "Cancelled by customer";

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;

    public ReservationService(ReservationRepository reservationRepository,
                            RestaurantTableRepository tableRepository,
                            CustomerRepository customerRepository,
                            RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public ReservationResponse createReservation(@NonNull CreateReservationRequest request) {
        validateReservationRequest(request);

        Customer customer = Objects.requireNonNull(
                findCustomerById(Objects.requireNonNull(request.getCustomerId())));
        RestaurantTable table = Objects.requireNonNull(
                findTableById(Objects.requireNonNull(request.getTableId())));

        validateReservationDateTime(request.getReservationDate(), request.getReservationTime());
        validateRestaurantHours(table.getRestaurant(), request.getReservationTime());
        validateTableCapacity(table, request.getNumberOfGuests());
        checkForTimeConflict(table, request.getReservationDate(), request.getReservationTime());

        Reservation reservation = Objects.requireNonNull(buildReservation(request, customer, table));
        Reservation saved = Objects.requireNonNull(reservationRepository.save(reservation));

        return Objects.requireNonNull(mapToReservationResponse(saved));
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getCustomerId() == null) {
            throw new ValidationException(ERROR_CUSTOMER_ID_REQUIRED);
        }
        if (request.getTableId() == null) {
            throw new ValidationException(ERROR_TABLE_ID_REQUIRED);
        }
        if (request.getReservationDate() == null || request.getReservationTime() == null) {
            throw new ValidationException(ERROR_DATE_TIME_REQUIRED);
        }
        if (request.getNumberOfGuests() == null || request.getNumberOfGuests() <= 0) {
            throw new ValidationException(ERROR_NUMBER_OF_GUESTS_POSITIVE);
        }
    }

    private Customer findCustomerById(@NonNull Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_CUSTOMER_NOT_FOUND, customerId));
    }

    private RestaurantTable findTableById(@NonNull Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_TABLE_NOT_FOUND, tableId));
    }

    private void validateReservationDateTime(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException(ERROR_RESERVATION_PAST_DATE);
        }
        if (date.isAfter(LocalDate.now().plusDays(MAX_ADVANCE_BOOKING_DAYS))) {
            throw new ValidationException(ERROR_MAX_ADVANCE_BOOKING);
        }
    }

    private void validateRestaurantHours(Restaurant restaurant, LocalTime reservationTime) {
        if (reservationTime.isBefore(restaurant.getOpeningTime()) || 
            reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(
                String.format(ERROR_OUTSIDE_RESTAURANT_HOURS,
                    reservationTime, restaurant.getOpeningTime(), restaurant.getClosingTime()));
        }
        LocalTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
        if (reservationTime.isBefore(restaurant.getOpeningTime())) {
            throw new ValidationException(ERROR_BEFORE_OPENING);
        }
        if (endTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(ERROR_AFTER_CLOSING);
        }
    }

    private void validateTableCapacity(RestaurantTable table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                String.format(ERROR_TABLE_CAPACITY_EXCEEDED, table.getCapacity(), numberOfGuests));
        }
    }

    private void checkForTimeConflict(RestaurantTable table, LocalDate date, LocalTime time) {
        LocalTime endTime = time.plusHours(RESERVATION_DURATION_HOURS);
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(), date, time, endTime, List.of(ReservationStatus.CANCELLED));
        if (!conflicts.isEmpty()) {
            throw new ConflictException(ERROR_TABLE_ALREADY_BOOKED);
        }
    }

    private Reservation buildReservation(CreateReservationRequest request,
                                        Customer customer, RestaurantTable table) {
        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.PENDING);
        return Objects.requireNonNull(reservation);
    }

    public ReservationResponse getReservationById(@NonNull Long id) {
        Reservation reservation = Objects.requireNonNull(findReservationById(id));
        return mapToReservationResponse(reservation);
    }

    private Reservation findReservationById(@NonNull Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESERVATION_NOT_FOUND, id));
    }

    public List<ReservationResponse> getReservationsByCustomer(@NonNull Long customerId) {
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    public void cancelReservation(@NonNull Long reservationId, String reason) {
        String cancellationReason = (reason != null && !reason.trim().isEmpty())
            ? reason.trim()
            : DEFAULT_CANCELLATION_REASON;
        Reservation reservation = Objects.requireNonNull(findReservationById(reservationId));
        validateCancellation(reservation);
        reservation.cancel(cancellationReason);
        reservationRepository.save(reservation);
    }

    private void validateCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ValidationException(ERROR_RESERVATION_ALREADY_CANCELLED);
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ValidationException(ERROR_CANNOT_CANCEL_COMPLETED);
        }
        LocalDateTime reservationDateTime = LocalDateTime.of(
                reservation.getReservationDate(), reservation.getReservationTime());
        if (LocalDateTime.now().plusHours(MIN_CANCELLATION_HOURS).isAfter(reservationDateTime)) {
            throw new ValidationException(ERROR_CANCEL_WITHIN_HOUR);
        }
    }

    public void confirmReservation(@NonNull Long reservationId) {
        Reservation reservation = Objects.requireNonNull(findReservationById(reservationId));
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ValidationException(ERROR_ONLY_PENDING_CAN_BE_CONFIRMED);
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);
    }

    public void completeReservation(@NonNull Long reservationId) {
        Reservation reservation = Objects.requireNonNull(findReservationById(reservationId));
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ValidationException(ERROR_ONLY_CONFIRMED_CAN_BE_COMPLETED);
        }
        LocalDateTime reservationDateTime = LocalDateTime.of(
                reservation.getReservationDate(), reservation.getReservationTime());
        if (LocalDateTime.now().isBefore(reservationDateTime)) {
            throw new ValidationException(ERROR_CANNOT_COMPLETE_FUTURE_RESERVATION);
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setCompletedAt(LocalDateTime.now());
        
        Customer customer = reservation.getCustomer();
        if (customer != null) {
            customer.recordVisit();
            customerRepository.save(customer);
        }
        
        reservationRepository.save(reservation);
    }

    public AvailabilityResponse checkAvailability(@NonNull CheckAvailabilityRequest request) {
        Restaurant restaurant = Objects.requireNonNull(findRestaurantById(Objects.requireNonNull(request.getRestaurantId())));
        List<RestaurantTable> availableTables = tableRepository
                .findAvailableTablesByCapacity(restaurant.getId(), request.getNumberOfGuests());
        List<LocalTime> availableSlots = calculateAvailableTimeSlots(restaurant, request.getDate(), availableTables);
        return buildAvailabilityResponse(restaurant, availableSlots);
    }

    private Restaurant findRestaurantById(@NonNull Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_RESTAURANT_NOT_FOUND, restaurantId));
    }

    private List<LocalTime> calculateAvailableTimeSlots(Restaurant restaurant, LocalDate date, List<RestaurantTable> tables) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime time = restaurant.getOpeningTime();
        while (time.isBefore(restaurant.getClosingTime().minusHours(RESERVATION_DURATION_HOURS))) {
            if (isTimeSlotAvailable(tables, date, time)) {
                slots.add(time);
            }
            time = time.plusMinutes(TIME_SLOT_INTERVAL_MINUTES);
        }
        return slots;
    }

    private boolean isTimeSlotAvailable(List<RestaurantTable> tables, LocalDate date, LocalTime time) {
        for (RestaurantTable table : tables) {
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    table.getId(), date, time, time.plusHours(RESERVATION_DURATION_HOURS),
                    List.of(ReservationStatus.CANCELLED));
            if (conflicts.isEmpty()) return true;
        }
        return false;
    }

    private AvailabilityResponse buildAvailabilityResponse(Restaurant restaurant, List<LocalTime> slots) {
        return Objects.requireNonNull(
                AvailabilityResponse.builder()
                                    .restaurantId(restaurant.getId())
                                    .restaurantName(restaurant.getName())
                                    .availableTimeSlots(slots)
                                    .build());
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        Objects.requireNonNull(reservation, ERROR_RESERVATION_CANNOT_BE_NULL);
        Objects.requireNonNull(reservation.getCustomer(), ERROR_RESERVATION_CUSTOMER_CANNOT_BE_NULL);
        Objects.requireNonNull(reservation.getTable(), ERROR_RESERVATION_TABLE_CANNOT_BE_NULL);
        Objects.requireNonNull(reservation.getTable().getRestaurant(), ERROR_TABLE_RESTAURANT_CANNOT_BE_NULL);
        return Objects.requireNonNull(
                ReservationResponse.builder()
                                   .id(reservation.getId())
                                   .reservationDate(reservation.getReservationDate())
                                   .reservationTime(reservation.getReservationTime())
                                   .numberOfGuests(reservation.getNumberOfGuests())
                                   .status(reservation.getStatus())
                                   .customerName(reservation.getCustomer().getName())
                                   .customerEmail(reservation.getCustomer().getEmail())
                                   .tableNumber(reservation.getTable().getTableNumber())
                                   .restaurantName(reservation.getTable().getRestaurant().getName())
                                   .createdAt(reservation.getCreatedAt())
                                   .build());
    }
}