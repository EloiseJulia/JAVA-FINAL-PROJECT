package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.dto.request.ReservationCreateRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.util.AppConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository restaurantTableRepository;

    public ReservationService(ReservationRepository reservationRepository,
            RestaurantRepository restaurantRepository,
            CustomerRepository customerRepository,
            RestaurantTableRepository restaurantTableRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
        this.restaurantTableRepository = restaurantTableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationCreateRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(AppConstants.CUSTOMER_NOT_FOUND + request.getCustomerId()));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.RESTAURANT_NOT_FOUND + request.getRestaurantId()));

        if (request.getReservationDate().equals(LocalDate.now()) &&
                request.getStartTime().isBefore(LocalTime.now())) {
            throw new BadRequestException("Cannot create a reservation in the past time.");
        }

        validateRestaurantHours(restaurant, request.getStartTime());

        RestaurantTable selectedTable = findAvailableTable(restaurant, request);

        Reservation reservation = buildReservationEntity(customer, selectedTable, request);
        Reservation saved = reservationRepository.save(reservation);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));
        return mapToResponse(reservation);
    }

    @Transactional(readOnly = true)
    public boolean checkAvailability(Long restaurantId, LocalDate date, LocalTime time, Integer guestCount) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.RESTAURANT_NOT_FOUND + restaurantId));

        if (time.isBefore(restaurant.getOpeningTime()) || time.isAfter(restaurant.getClosingTime())) {
            return false;
        }

        ReservationCreateRequest dummyRequest = new ReservationCreateRequest();
        dummyRequest.setReservationDate(date);
        dummyRequest.setStartTime(time);
        dummyRequest.setGuestCount(guestCount);

        try {
            findAvailableTable(restaurant, dummyRequest);
            return true;
        } catch (ConflictException e) {
            return false;
        }
    }

    private void validateRestaurantHours(Restaurant restaurant, LocalTime reqTime) {
        LocalTime lastSeatingTime = restaurant.getClosingTime().minusHours(AppConstants.DINING_DURATION_HOURS);

        if (reqTime.isBefore(restaurant.getOpeningTime()) || reqTime.isAfter(lastSeatingTime)) {
            throw new BadRequestException("Reservation time must be between "
                    + restaurant.getOpeningTime() + " and " + lastSeatingTime
                    + ". (Restaurant closes at " + restaurant.getClosingTime() + ")");
        }
    }

    private RestaurantTable findAvailableTable(Restaurant restaurant, ReservationCreateRequest request) {
        List<RestaurantTable> suitableTables = restaurantTableRepository.findByRestaurantId(restaurant.getId())
                .stream()
                .filter(table -> table.getCapacity() >= request.getGuestCount())
                .sorted((t1, t2) -> t1.getCapacity().compareTo(t2.getCapacity()))
                .collect(Collectors.toList());

        if (suitableTables.isEmpty()) {
            throw new ConflictException("No tables found for party size of " + request.getGuestCount());
        }

        for (RestaurantTable table : suitableTables) {
            if (isTableFree(table, request)) {
                return table;
            }
        }

        throw new ConflictException("No tables available for the selected time slot");
    }

    private Reservation buildReservationEntity(Customer customer, RestaurantTable table,
            ReservationCreateRequest request) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservation;
    }

    private boolean isTableFree(RestaurantTable table, ReservationCreateRequest request) {
        List<Reservation> existingReservations = reservationRepository.findActiveReservationsByTableDate(
                table.getId(), request.getReservationDate());

        LocalTime newStart = request.getStartTime();
        LocalTime newEnd = newStart.plusHours(AppConstants.DINING_DURATION_HOURS);

        for (Reservation existing : existingReservations) {
            LocalTime existStart = existing.getStartTime();
            LocalTime existEnd = existStart.plusHours(AppConstants.DINING_DURATION_HOURS);

            if (newStart.isBefore(existEnd) && newEnd.isAfter(existStart)) {
                return false;
            }
        }
        return true;
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    private ReservationResponse mapToResponse(Reservation r) {
        ReservationResponse response = new ReservationResponse();
        response.setId(r.getId());
        response.setCustomerName(r.getCustomer().getFirstName() + " " + r.getCustomer().getLastName());
        response.setRestaurantName(r.getTable().getRestaurant().getName());
        response.setTableNumber(r.getTable().getTableNumber());
        response.setTableName(r.getTable().getTableNumber());
        response.setReservationDate(r.getReservationDate());
        response.setStartTime(r.getStartTime());
        response.setGuestCount(r.getGuestCount());
        response.setStatus(r.getStatus());
        return response;
    }
}