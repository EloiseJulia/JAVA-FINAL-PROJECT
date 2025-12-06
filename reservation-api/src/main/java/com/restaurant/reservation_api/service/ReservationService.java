package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.ApplicationConstants;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@Transactional
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    

    public ReservationService(ReservationRepository reservationRepository,
                             CustomerRepository customerRepository,
                             RestaurantRepository restaurantRepository,
                             RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }
    

    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = validateCustomerExists(request.getCustomerId());
        Restaurant restaurant = validateRestaurantExists(request.getRestaurantId());
        RestaurantTable table = validateTableExists(request.getTableId());

        validateTableBelongsToRestaurant(table, restaurant);
        validateReservationBusinessRules(request, table, restaurant);
        validateNoDoubleBooking(request, table);

        Reservation reservation = new Reservation(
            request.getDate(),
            request.getTime(),
            request.getNumberOfGuests(),
            customer,
            table,
            restaurant
        );
  
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToResponse(savedReservation);
    }
    

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forReservation(id));
        
        return mapToResponse(reservation);
    }
    

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        customerRepository.findById(customerId)
            .orElseThrow(() -> ResourceNotFoundException.forCustomer(customerId));
        
        return reservationRepository.findByCustomerId(customerId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> ResourceNotFoundException.forReservation(reservationId));
        
        try {
            reservation.cancel();
        } catch (IllegalStateException e) {
            throw new ConflictException(e.getMessage());
        }
        
        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    private Customer validateCustomerExists(Long customerId) {
        return customerRepository.findById(customerId)
            .orElseThrow(() -> ResourceNotFoundException.forCustomer(customerId));
    }
    

    private Restaurant validateRestaurantExists(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> ResourceNotFoundException.forRestaurant(restaurantId));
    }
    

    private RestaurantTable validateTableExists(Long tableId) {
        return tableRepository.findById(tableId)
            .orElseThrow(() -> ResourceNotFoundException.forTable(tableId));
    }
    

    private void validateTableBelongsToRestaurant(RestaurantTable table, Restaurant restaurant) {
        if (!table.getRestaurant().getId().equals(restaurant.getId())) {
            throw new BadRequestException(
                String.format("Table %s does not belong to restaurant %s",
                    table.getTableNumber(), restaurant.getName())
            );
        }
    }
    

    private void validateReservationBusinessRules(CreateReservationRequest request,
                                                 RestaurantTable table,
                                                 Restaurant restaurant) {
        validateNumberOfGuests(request.getNumberOfGuests(), table.getCapacity());
        validateNotPastReservation(request.getDate(), request.getTime());
        validateDuringRestaurantHours(request.getTime(), restaurant);
        validateAdvanceReservationLimit(request.getDate());
    }

    private void validateNumberOfGuests(Integer numberOfGuests, Integer tableCapacity) {
        if (numberOfGuests > tableCapacity) {
            throw BadRequestException.forInvalidNumberOfGuests(numberOfGuests, tableCapacity);
        }
        
        if (numberOfGuests < ApplicationConstants.RESERVATION_MIN_GUESTS) {
            throw new BadRequestException(
                String.format("At least %d guest is required",
                    ApplicationConstants.RESERVATION_MIN_GUESTS)
            );
        }
    }
    

    private void validateNotPastReservation(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw BadRequestException.forPastReservation();
        }
    }
    

    private void validateDuringRestaurantHours(LocalTime time, Restaurant restaurant) {
        if (!restaurant.isOpenAt(time)) {
            throw BadRequestException.forOutsideOpeningHours();
        }
    }

    private void validateAdvanceReservationLimit(LocalDate date) {
        LocalDate maxAdvanceDate = LocalDate.now().plusDays(
            ApplicationConstants.ADVANCE_RESERVATION_DAYS
        );
        
        if (date.isAfter(maxAdvanceDate)) {
            throw new BadRequestException(
                String.format("Cannot make reservations more than %d days in advance",
                    ApplicationConstants.ADVANCE_RESERVATION_DAYS)
            );
        }
    }
    

    private void validateNoDoubleBooking(CreateReservationRequest request, RestaurantTable table) {
        LocalTime endTime = request.getTime().plusHours(
            ApplicationConstants.RESERVATION_DURATION_HOURS
        );
        
        List<ReservationStatus> excludedStatuses = List.of(
            ReservationStatus.CANCELLED
        );
        
        List<Reservation> conflictingReservations = reservationRepository
            .findConflictingReservations(
                table.getId(),
                request.getDate(),
                request.getTime(),
                endTime,
                excludedStatuses
            );
        
        if (!conflictingReservations.isEmpty()) {
            throw ConflictException.forDoubleBooking();
        }
    }
    

    private ReservationResponse mapToResponse(Reservation reservation) {
        return ReservationResponse.builder()
            .id(reservation.getId())
            .date(reservation.getDate())
            .time(reservation.getTime())
            .numberOfGuests(reservation.getNumberOfGuests())
            .status(reservation.getStatus().name())
            .customerId(reservation.getCustomer().getId())
            .customerName(reservation.getCustomer().getName())
            .restaurantId(reservation.getRestaurant().getId())
            .restaurantName(reservation.getRestaurant().getName())
            .tableId(reservation.getTable().getId())
            .tableNumber(reservation.getTable().getTableNumber())
            .tableCapacity(reservation.getTable().getCapacity())
            .build();
    }
}