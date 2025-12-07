// service/ReservationService.java
package com.restaurant.service;

import com.restaurant.dto.request.*;
import com.restaurant.dto.response.*;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    private final TableService tableService;

    public ReservationService(ReservationRepository reservationRepository,
            RestaurantTableRepository tableRepository,
            CustomerService customerService,
            RestaurantService restaurantService,
            TableService tableService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository; 
        this.customerService = customerService; 
        this.restaurantService = restaurantService;
        this.tableService = tableService; 
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);
        Customer customer = customerService.findCustomerById(request.getCustomerId());
        Restaurant restaurant = restaurantService.findRestaurantById(request.getRestaurantId());
        validateRestaurantHours(restaurant, request.getReservationTime());
        RestaurantTable table = findOrAssignTable(
                request.getTableId(), restaurant, request.getNumberOfGuests(),
                request.getReservationTime());
        checkForDoubleBooking(table, request.getReservationTime());
        Reservation reservation = new Reservation(
                request.getReservationTime(),
                request.getNumberOfGuests(),
                customer,
                table);

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return mapToReservationResponse(reservation);
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        // Verify customer exists
        customerService.findCustomerById(customerId);

        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getReservationsByRestaurantId(Long restaurantId) {
        // Verify restaurant exists
        restaurantService.findRestaurantById(restaurantId);

        return reservationRepository.findByRestaurantId(restaurantId).stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        Reservation reservation = findReservationById(id);
        if (!canModifyReservation(reservation)) {
            throw new ValidationException(
                    "Cannot modify a reservation with status: " + reservation.getStatus());
        }
        if (request.getReservationTime() != null) {
            // Validate new time
            if (request.getReservationTime().isBefore(LocalDateTime.now())) {
                throw new ValidationException("New reservation time must be in the future");
            }
            validateRestaurantHours(reservation.getTable().getRestaurant(),
                    request.getReservationTime());
            checkForDoubleBooking(reservation.getTable(), request.getReservationTime());
            reservation.setReservationTime(request.getReservationTime());
        }
        if (request.getNumberOfGuests() != null) {
            if (request.getNumberOfGuests() > reservation.getTable().getCapacity()) {
                throw new ValidationException(
                        "Number of guests exceeds table capacity");
            }
            reservation.setNumberOfGuests(request.getNumberOfGuests());
        }
        if (request.getTableId() != null) {
            RestaurantTable newTable = tableService.findTableById(request.getTableId());
            if (!newTable.getRestaurant().getId().equals(
                    reservation.getTable().getRestaurant().getId())) {
                throw new ValidationException(
                        "Cannot move reservation to different restaurant");
            }
            if (reservation.getNumberOfGuests() > newTable.getCapacity()) {
                throw new ValidationException(
                        "Number of guests exceeds new table capacity");
            }
            checkForDoubleBooking(newTable, reservation.getReservationTime());
            reservation.setTable(newTable);
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservationById(id);

        // Check if reservation can be cancelled
        if (!canCancelReservation(reservation)) {
            throw new ValidationException(
                    "Cannot cancel a reservation with status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(cancelledReservation);
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservationById(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ValidationException(
                    "Only PENDING reservations can be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation confirmedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(confirmedReservation);
    }

public ReservationResponse completeReservation(Long id) {
    Reservation reservation = findReservationById(id);

    if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
        throw new ValidationException(
                "Only CONFIRMED reservations can be completed");
    }
    if (reservation.getReservationTime().isAfter(LocalDateTime.now())) {
        throw new ValidationException(
                "Cannot complete reservation before the scheduled time");
    }

    reservation.setStatus(ReservationStatus.COMPLETED);
    Reservation completedReservation = reservationRepository.save(reservation);
    return mapToReservationResponse(completedReservation);
}


    public AvailabilityResponse checkAvailability(Long restaurantId,
            LocalDateTime dateTime,
            int partySize) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);

        // Validate restaurant hours
        validateRestaurantHours(restaurant, dateTime);

        // Calculate time window for conflict checking (2-hour slot)
        LocalDateTime startTime = dateTime.minusHours(1);
        LocalDateTime endTime = dateTime.plusHours(1);

        // Find available tables
        List<RestaurantTable> availableTables = findAvailableTables(
                restaurantId, startTime, endTime, partySize);

        // Map to response
        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurantId);
        response.setRestaurantName(restaurant.getName());
        response.setDateTime(dateTime);
        response.setPartySize(partySize);
        response.setTotalAvailableTables(availableTables.size());

        List<AvailableTableResponse> tableResponses = availableTables.stream()
                .map(this::mapToAvailableTableResponse)
                .collect(Collectors.toList());
        response.setAvailableTables(tableResponses);

        return response;
    }

    // Private helper methods
    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation time must be in the future");
        }

        if (request.getNumberOfGuests() <= 0) {
            throw new ValidationException("Number of guests must be positive");
        }
    }

    private void validateRestaurantHours(Restaurant restaurant, LocalDateTime dateTime) {
        LocalTime reservationTime = dateTime.toLocalTime();

        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(
                    String.format("Restaurant is only open from %s to %s",
                            restaurant.getOpeningTime(), restaurant.getClosingTime()));
        }
    }

    private RestaurantTable findOrAssignTable(Long tableId, Restaurant restaurant,
            int numberOfGuests, LocalDateTime reservationTime) {
        if (tableId != null) {
            // Use specified table
            RestaurantTable table = tableService.findTableById(tableId);

            // Verify table belongs to this restaurant
            if (!table.getRestaurant().getId().equals(restaurant.getId())) {
                throw new ValidationException(
                        "Table does not belong to the specified restaurant");
            }

            // Check capacity
            if (numberOfGuests > table.getCapacity()) {
                throw new ValidationException(
                        "Number of guests exceeds table capacity");
            }

            return table;
        } else {
            // Auto-assign a table
            List<RestaurantTable> availableTables = findAvailableTables(
                    restaurant.getId(),
                    reservationTime.minusHours(1),
                    reservationTime.plusHours(1),
                    numberOfGuests);

            if (availableTables.isEmpty()) {
                throw new ConflictException("No available tables for the requested time");
            }

            // Choose the smallest table that fits the party
            return availableTables.stream()
                    .filter(table -> table.getCapacity() >= numberOfGuests)
                    .sorted((t1, t2) -> Integer.compare(t1.getCapacity(), t2.getCapacity()))
                    .findFirst()
                    .orElseThrow(() -> new ConflictException("No suitable table available"));
        }
    }

    private List<RestaurantTable> findAvailableTables(Long restaurantId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            int minCapacity) {
        // First get all tables with sufficient capacity
        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(
                restaurantId, minCapacity);

        // Then filter out tables with conflicting reservations
        return suitableTables.stream()
                .filter(table -> !hasConflictingReservation(table, startTime, endTime))
                .collect(Collectors.toList());
    }

    private boolean hasConflictingReservation(RestaurantTable table,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(), startTime, endTime);
        return !conflicts.isEmpty();
    }

    private void checkForDoubleBooking(RestaurantTable table, LocalDateTime reservationTime) {
        boolean hasConflict = reservationRepository.existsConflictingReservation(
                table.getId(), reservationTime);

        if (hasConflict) {
            throw new ConflictException("Table is already booked for this time");
        }
    }

    private boolean canModifyReservation(Reservation reservation) {
        return reservation.getStatus() == ReservationStatus.PENDING ||
                reservation.getStatus() == ReservationStatus.CONFIRMED;
    }

    private boolean canCancelReservation(Reservation reservation) {
        return canModifyReservation(reservation);
    }

    public Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());

        // Map customer
        Customer customer = reservation.getCustomer();
        CustomerSummaryResponse customerResponse = new CustomerSummaryResponse();
        customerResponse.setId(customer.getId());
        customerResponse.setFirstName(customer.getFirstName());
        customerResponse.setLastName(customer.getLastName());
        customerResponse.setEmail(customer.getEmail());
        response.setCustomer(customerResponse);

        // Map table
        RestaurantTable table = reservation.getTable();
        TableSummaryResponse tableResponse = new TableSummaryResponse();
        tableResponse.setId(table.getId());
        tableResponse.setTableNumber(table.getTableNumber());
        tableResponse.setCapacity(table.getCapacity());
        response.setTable(tableResponse);

        // Map restaurant
        Restaurant restaurant = table.getRestaurant();
        RestaurantSummaryResponse restaurantResponse = new RestaurantSummaryResponse();
        restaurantResponse.setId(restaurant.getId());
        restaurantResponse.setName(restaurant.getName());
        restaurantResponse.setAddress(restaurant.getAddress());
        response.setRestaurant(restaurantResponse);

        return response;
    }

    private AvailableTableResponse mapToAvailableTableResponse(RestaurantTable table) {
        AvailableTableResponse response = new AvailableTableResponse();
        response.setTableId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        return response;
    }
}