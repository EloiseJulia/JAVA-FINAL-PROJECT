package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.TimeSlotResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;
    private static final String CUSTOMER_NOT_FOUND = "Customer not found with id: %d";
    private static final String TABLE_NOT_FOUND = "Table not found with id: %d";
    private static final String RESERVATION_NOT_FOUND = "Reservation not found with id: %d";
    private static final String CAPACITY_EXCEEDED = "Number of guests (%d) exceeds table capacity (%d)";
    private static final String OUTSIDE_OPENING_HOURS = "Reservation time is outside restaurant opening hours";
    private static final String DOUBLE_BOOKING = "Table is already reserved for this time slot";
    private static final String CANNOT_CANCEL = "Only PENDING or CONFIRMED reservations can be cancelled";
    private static final String PAST_RESERVATION = "Cannot create reservation in the past";

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public ReservationService(ReservationRepository reservationRepository,
                             CustomerRepository customerRepository,
                             TableRepository tableRepository,
                             RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationTime(request.getReservationTime());

        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format(CUSTOMER_NOT_FOUND, request.getCustomerId())));

        Table table = tableRepository.findById(request.getTableId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format(TABLE_NOT_FOUND, request.getTableId())));

        validateCapacity(table, request.getNumberOfGuests());
        validateOpeningHours(table.getRestaurant(), request.getReservationTime());
        validateNoDoubleBooking(table, request.getReservationTime());

        Reservation reservation = new Reservation(
            request.getReservationTime(),
            request.getNumberOfGuests(),
            ReservationStatus.PENDING,
            customer,
            table
        );

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException(String.format(RESERVATION_NOT_FOUND, id)));
        return mapToResponse(reservation);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException(String.format(RESERVATION_NOT_FOUND, id)));

        if (reservation.getStatus() != ReservationStatus.PENDING 
            && reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException(CANNOT_CANCEL);
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToResponse(updatedReservation);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format(CUSTOMER_NOT_FOUND, customerId)));

        return reservationRepository.findByCustomerId(customerId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public AvailabilityResponse getRestaurantAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Restaurant not found with id: %d", restaurantId)));

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
        List<Reservation> existingReservations = reservationRepository
            .findByRestaurantIdAndDate(restaurantId, startOfDay, endOfDay);

        List<TimeSlotResponse> availableSlots = calculateAvailableSlots(
            restaurant, date, existingReservations);

        return new AvailabilityResponse(
            restaurant.getId(),
            restaurant.getName(),
            date.toString(),
            availableSlots
        );
    }

    private void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException(PAST_RESERVATION);
        }
    }

    private void validateCapacity(Table table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(String.format(CAPACITY_EXCEEDED, numberOfGuests, table.getCapacity()));
        }
    }

    private void validateOpeningHours(Restaurant restaurant, LocalDateTime reservationTime) {
        LocalTime reservationTimeOnly = reservationTime.toLocalTime();
        if (reservationTimeOnly.isBefore(restaurant.getOpeningTime()) 
            || reservationTimeOnly.isAfter(restaurant.getClosingTime().minusHours(RESERVATION_DURATION_HOURS))) {
            throw new ValidationException(OUTSIDE_OPENING_HOURS);
        }
    }

    private void validateNoDoubleBooking(Table table, LocalDateTime reservationTime) {
        LocalDateTime slotStart = reservationTime;
        LocalDateTime slotEnd = reservationTime.plusHours(RESERVATION_DURATION_HOURS);

        List<ReservationStatus> activeStatuses = Arrays.asList(
            ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
            table.getId(), slotStart, slotEnd, activeStatuses);

        if (!conflicts.isEmpty()) {
            throw new ConflictException(DOUBLE_BOOKING);
        }
    }

    private List<TimeSlotResponse> calculateAvailableSlots(Restaurant restaurant, 
                                                             LocalDate date,
                                                             List<Reservation> existingReservations) {
        List<TimeSlotResponse> slots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        while (currentTime.isBefore(closingTime.minusHours(RESERVATION_DURATION_HOURS - 1))) {
            LocalTime slotEnd = currentTime.plusHours(RESERVATION_DURATION_HOURS);
            LocalDateTime slotStartDateTime = date.atTime(currentTime);
            LocalDateTime slotEndDateTime = date.atTime(slotEnd);

            int availableTables = countAvailableTables(
                restaurant, slotStartDateTime, slotEndDateTime, existingReservations);

            slots.add(new TimeSlotResponse(currentTime, slotEnd, availableTables));
            currentTime = currentTime.plusHours(1);
        }

        return slots;
    }

    private int countAvailableTables(Restaurant restaurant, 
                                     LocalDateTime slotStart,
                                     LocalDateTime slotEnd,
                                     List<Reservation> existingReservations) {
        int totalTables = restaurant.getTables().size();
        List<ReservationStatus> activeStatuses = Arrays.asList(
            ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

        long bookedTables = restaurant.getTables().stream()
            .filter(table -> {
                boolean hasConflict = existingReservations.stream()
                    .anyMatch(reservation -> 
                        reservation.getTable().getId().equals(table.getId())
                        && activeStatuses.contains(reservation.getStatus())
                        && isTimeOverlapping(
                            reservation.getReservationTime(),
                            reservation.getReservationTime().plusHours(RESERVATION_DURATION_HOURS),
                            slotStart, slotEnd));
                return hasConflict;
            })
            .count();

        return (int) (totalTables - bookedTables);
    }

    private boolean isTimeOverlapping(LocalDateTime start1, LocalDateTime end1,
                                     LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getReservationTime(),
            reservation.getNumberOfGuests(),
            reservation.getStatus(),
            reservation.getCustomer().getId(),
            reservation.getCustomer().getName(),
            reservation.getTable().getId(),
            reservation.getTable().getTableNumber(),
            reservation.getTable().getRestaurant().getId(),
            reservation.getTable().getRestaurant().getName()
        );
    }
}

