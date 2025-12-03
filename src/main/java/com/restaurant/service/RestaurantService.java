package com.restaurant.service;

import com.restaurant.dto.request.ReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.exception.ConflictException;
import com.restaurant.model.*;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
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
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository,
            RestaurantRepository restaurantRepository,
            RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    public ReservationResponse createReservation(ReservationRequest request) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found with id: " + request.getRestaurantId()));

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        validateReservation(request, restaurant, table);

        Reservation reservation = new Reservation(
                restaurant,
                table,
                customer,
                request.getReservationDate(),
                request.getReservationTime(),
                request.getNumberOfGuests());

        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    private void validateReservation(ReservationRequest request, Restaurant restaurant, RestaurantTable table) {
        LocalDateTime reservationDateTime = LocalDateTime.of(request.getReservationDate(),
                request.getReservationTime());
        LocalDateTime now = LocalDateTime.now();

        if (reservationDateTime.isBefore(now)) {
            throw new ValidationException("Cannot make reservation in the past");
        }

        if (request.getReservationTime().isBefore(restaurant.getOpeningTime()) ||
                request.getReservationTime().isAfter(restaurant.getClosingTime().minusHours(1))) {
            throw new ValidationException("Reservation time must be within restaurant opening hours (" +
                    restaurant.getOpeningTime() + " - " + restaurant.getClosingTime() + ")");
        }

        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new ValidationException("Number of guests exceeds table capacity. Max: " + table.getCapacity());
        }

        List<ReservationStatus> excludedStatuses = Arrays.asList(ReservationStatus.CANCELLED);
        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                table.getId(),
                request.getReservationDate(),
                request.getReservationTime(),
                excludedStatuses);

        if (!conflictingReservations.isEmpty()) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return convertToResponse(restaurant);
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);
        return convertToResponse(updated);
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only pending reservations can be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updated = reservationRepository.save(reservation);
        return convertToResponse(updated);
    }

    public List<RestaurantTable> checkAvailability(Long restaurantId, LocalDate date, Integer partySize) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacity(restaurantId, partySize);

        List<ReservationStatus> excludedStatuses = Arrays.asList(ReservationStatus.CANCELLED);

        return suitableTables.stream()
                .filter(table -> {
                    List<Reservation> reservations = reservationRepository.findByTableAndDate(
                            table.getId(), date, excludedStatuses);
                    return reservations.size() < 3;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    private ReservationResponse convertToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRestaurant().getId(),
                reservation.getTable().getId(),
                reservation.getCustomer().getId(),
                reservation.getReservationDate(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus().toString(),
                reservation.getSpecialRequests(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt());
    }
}

@Service
@Transactional
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
            RestaurantTableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found with id: " + id));
        return convertToResponse(restaurant);
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getOpeningTime(),
                request.getClosingTime());
        restaurant.setPhone(request.getPhone());
        restaurant.setDescription(request.getDescription());

        Restaurant saved = restaurantRepository.save(restaurant);
        return convertToResponse(saved);
    }

    public RestaurantTable addTableToRestaurant(Long restaurantId, String tableNumber, Integer capacity,
            String description) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        RestaurantTable table = new RestaurantTable(tableNumber, capacity, restaurant);
        table.setDescription(description);

        return tableRepository.save(table);
    }

    public List<RestaurantTable> getRestaurantTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                restaurant.getDescription());
    }
}