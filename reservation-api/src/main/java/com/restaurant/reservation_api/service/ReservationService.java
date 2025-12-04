package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.reservation_api.model.ReservationStatus.CANCELLED;
import static com.restaurant.reservation_api.model.ReservationStatus.CONFIRMED;
import static com.restaurant.reservation_api.model.ReservationStatus.PENDING;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantTableRepository tableRepository;

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerService.getCustomerById(request.getCustomerId());
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));

        Restaurant restaurant = table.getRestaurant();
        validateAllBusinessRules(request, table, restaurant);
        checkDoubleBooking(table, request.getDate(), request.getTime());

        Reservation reservation = mapRequestToEntity(request, customer, table);
        reservation.setStatus(CONFIRMED);
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapEntityToResponse(savedReservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationDetails(Long id) {
        Reservation reservation = getReservationById(id);
        return mapEntityToResponse(reservation);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);

        validateCancellationStatus(reservation);

        reservation.setStatus(CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);

        return mapEntityToResponse(cancelledReservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservationHistory(Long customerId) {
        customerService.getCustomerById(customerId);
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
        LocalTime requestedEndTime = time.plusHours(2);
        LocalTime closingTime = restaurant.getCloseTime();

        if (time.isBefore(restaurant.getOpenTime()) || requestedEndTime.isAfter(closingTime)) {
            throw new ValidationException(String.format(
                    "Reservation time (%s) is outside of restaurant operating hours (%s - %s).",
                    time, restaurant.getOpenTime(), closingTime));
        }
    }

    private void checkDoubleBooking(RestaurantTable table, LocalDate date, LocalTime requestedStartTime) {
        LocalTime requestedEndTime = requestedStartTime.plusHours(2);

        List<Reservation> conflictingReservations = reservationRepository
                .findByTableIdAndDateAndStatusNot(table.getId(), date, ReservationStatus.CANCELLED)
                .stream()
                .filter(reservation -> reservation.getStatus() == PENDING || reservation.getStatus() == CONFIRMED)
                .collect(Collectors.toList());

        for (Reservation existingReservation : conflictingReservations) {
            LocalTime existingEndTime = existingReservation.getTime().plusHours(2);
            if (existingReservation.getTime().isBefore(requestedEndTime)
                    && existingEndTime.isAfter(requestedStartTime)) {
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
        response.setTableId(reservation.getTable().getId());
        response.setRestaurantId(reservation.getTable().getRestaurant().getId());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setDate(reservation.getDate());
        response.setTime(reservation.getTime());
        response.setPartySize(reservation.getNumGuests());
        response.setStatus(reservation.getStatus());
        return response;
    }
}