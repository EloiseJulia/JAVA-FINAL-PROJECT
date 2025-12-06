package com.restaurant.service;

import com.restaurant.dto.ReservationRequest;
import com.restaurant.dto.ReservationResponse;
import com.restaurant.entity.Customer;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.service.BusinessRules.DINING_DURATION_HOURS;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              RestaurantRepository restaurantRepository,
                              CustomerRepository customerRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        Long restaurantId = request.restaurantId();
        if (restaurantId == null) {
            throw new BadRequestException("Restaurant ID is required");
        }
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        Long customerId = request.customerId();
        if (customerId == null) {
            throw new BadRequestException("Customer ID is required");
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        validateOpeningHours(request.date(), request.time(), restaurant);

        RestaurantTable table = findAvailableTable(restaurant, request.date(), request.time(), request.guestCount());

        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.date());
        reservation.setReservationTime(request.time());
        reservation.setGuestCount(request.guestCount());
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCustomer(customer);
        reservation.setTable(table);

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        if (id == null) {
            throw new BadRequestException("Reservation ID required");
        }
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
            reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already processed");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    @Transactional
    public ReservationResponse updateStatus(Long id, ReservationStatus status) {
        if (id == null) {
             throw new BadRequestException("Reservation ID required");
        }
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        validateStatusTransition(reservation.getStatus(), status);

        reservation.setStatus(status);
        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    private void validateStatusTransition(ReservationStatus current, ReservationStatus status) {
        if (current == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot update a cancelled reservation");
        }
        if (current == ReservationStatus.COMPLETED) {
            throw new ConflictException("Reservation already completed");
        }
        if (status == ReservationStatus.CANCELLED) {
            throw new ConflictException("Use cancel endpoint to cancel a reservation");
        }
        if (status == ReservationStatus.PENDING) {
            throw new ConflictException("Cannot revert a reservation to pending");
        }
        if (status == ReservationStatus.COMPLETED && current != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed reservations can be completed");
        }
    }

    public List<ReservationResponse> getReservationsByCustomer(Long customerId) {
        if (customerId == null) {
            throw new BadRequestException("Customer ID required");
        }
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        if (id == null) {
            throw new BadRequestException("Reservation ID required");
        }
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return mapToResponse(reservation);
    }

    private void validateOpeningHours(LocalDate requestDate, LocalTime requestTime, Restaurant restaurant) {
        if (requestDate.isEqual(LocalDate.now()) && requestTime.isBefore(LocalTime.now())) {
            throw new BadRequestException("Cannot book a time in the past");
        }
        LocalTime endTime = requestTime.plusHours(DINING_DURATION_HOURS);
        boolean wrapsToNextDay = endTime.isBefore(requestTime);
        if (requestTime.isBefore(restaurant.getOpenTime()) || wrapsToNextDay || endTime.isAfter(restaurant.getCloseTime())) {
            throw new ConflictException("Reservation time is outside of opening hours");
        }
    }

    private RestaurantTable findAvailableTable(Restaurant restaurant, LocalDate date, LocalTime time, Integer guests) {
        Long restaurantId = restaurant.getId();
        if (restaurantId == null) {
             throw new ResourceNotFoundException("Restaurant ID cannot be null");
        }
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .filter(table -> table.getCapacity() >= guests)
                .filter(table -> isTableFree(table, date, time))
                .findFirst()
                .orElseThrow(() -> new ConflictException("No tables available for this time and guest count"));
    }

    private boolean isTableFree(RestaurantTable table, LocalDate date, LocalTime time) {
        Long tableId = table.getId();
        if (tableId == null) {
            return false; // Or throw exception
        }
        List<Reservation> existingReservations = reservationRepository.findByTableIdAndReservationDate(tableId, date);

        for (Reservation res : existingReservations) {
            if (res.getStatus() == ReservationStatus.CANCELLED) {
                continue;
            }

            LocalTime existingTime = res.getReservationTime();
            if (time.isBefore(existingTime.plusHours(DINING_DURATION_HOURS)) &&
                time.plusHours(DINING_DURATION_HOURS).isAfter(existingTime)) {
                return false;
            }
        }
        return true;
    }

    private ReservationResponse mapToResponse(Reservation res) {
        RestaurantTable table = res.getTable();
        Customer customer = res.getCustomer();
        Restaurant restaurant = table.getRestaurant();
        
        return new ReservationResponse(
                res.getId(),
                restaurant.getId(),
                restaurant.getName(),
                customer.getId(),
                customer.getFirstName(),
                table.getTableNumber(),
                res.getReservationDate(),
                res.getReservationTime(),
                res.getGuestCount(),
                res.getStatus().name()
        );
    }
}
