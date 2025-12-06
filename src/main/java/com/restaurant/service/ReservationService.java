package com.restaurant.service;

import com.restaurant.DTO.request.CreateReservationRequest;
import com.restaurant.DTO.response.CustomerResponse;
import com.restaurant.DTO.response.ReservationResponse;
import com.restaurant.DTO.response.RestaurantSummary;
import com.restaurant.DTO.response.TableSummary;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.entity.Customer;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.entity.enums.ReservationStatus;
import com.restaurant.repo.CustomerRepo;
import com.restaurant.repo.ReservationRepo;
import com.restaurant.repo.TableRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;
    private final ReservationRepo reservationRepository;
    private final CustomerRepo customerRepository;
    private final TableRepo tableRepository;

    public ReservationService(ReservationRepo reservationRepository, CustomerRepo customerRepository,
            TableRepo tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. Validate reservation time
        validateReservationTime(request.getReservationTime());

        // 2. Get and validate customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        // 3. Get and validate table
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + request.getTableId()));

        // 4. Validate table capacity
        validateTableCapacity(table, request.getNumberOfGuests());

        // 5. Validate restaurant operating hours
        Restaurant restaurant = table.getRestaurant();
        validateRestaurantHours(restaurant, request.getReservationTime());

        // 6. Validate no conflicting reservations
        validateNoConflictingReservations(table, request.getReservationTime());

        // 7. Create and save reservation
        Reservation reservation = new Reservation(
                request.getReservationTime(),
                request.getNumberOfGuests(),
                customer,
                table);
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return mapToReservationResponse(reservation);
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + customerId);
        }

        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Cannot confirm reservation with status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel reservation with status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    @Transactional
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Cannot complete reservation with status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    private void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot create a reservation for a past time");
        }
    }

    private void validateTableCapacity(RestaurantTable table, int numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ConflictException("Table capacity exceeded. Table capacity: " + table.getCapacity() +
                    ", Requested guests: " + numberOfGuests);
        }
    }

    private void validateRestaurantHours(Restaurant restaurant, LocalDateTime reservationTime) {
        LocalDateTime openingTime = LocalDateTime.of(
                reservationTime.toLocalDate(),
                restaurant.getOpeningTime());
        LocalDateTime closingTime = LocalDateTime.of(
                reservationTime.toLocalDate(),
                restaurant.getClosingTime());
        LocalDateTime reservationEndTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);

        if (reservationTime.isBefore(openingTime) || reservationEndTime.isAfter(closingTime)) {
            throw new ConflictException("Reservation time is outside restaurant operating hours. " +
                    "Opening: " + restaurant.getOpeningTime() + ", Closing: " + restaurant.getClosingTime());
        }
    }

    private void validateNoConflictingReservations(RestaurantTable table, LocalDateTime reservationTime) {
        LocalDateTime startTime = reservationTime.minusHours(RESERVATION_DURATION_HOURS);
        LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                table,
                ReservationStatus.CANCELLED,
                startTime,
                endTime);

        if (!conflictingReservations.isEmpty()) {
            throw new ConflictException("Table is already reserved for this time slot");
        }
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        Customer customer = reservation.getCustomer();
        RestaurantTable table = reservation.getTable();
        Restaurant restaurant = table.getRestaurant();

        CustomerResponse customerResponse = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail());

        TableSummary tableSummary = new TableSummary(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity());

        RestaurantSummary restaurantSummary = new RestaurantSummary(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone());

        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                customerResponse,
                tableSummary,
                restaurantSummary);
    }
}
