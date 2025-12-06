package com.restaurant.reservation_api.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;

import com.restaurant.reservation_api.constant.BusinessConstants;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.enums.Role;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository restaurantTableRepository;

    public ReservationService(ReservationRepository reservationRepository, RestaurantRepository restaurantRepository,
            CustomerRepository customerRepository, RestaurantTableRepository restaurantTableRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.customerRepository = customerRepository;
        this.restaurantTableRepository = restaurantTableRepository;
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        ReservationResponse reservationResponse = convertToResponse(reservation);
        return reservationResponse;
    }

    public void cancelReservation(Long reservationId, String currentUserEmail) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));

        Customer currentUser = customerRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        boolean isOwner = reservation.getCustomer().getEmail().equals(currentUserEmail);
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to cancel this reservation");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already cancelled or completed");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<ReservationResponse> getMyReservations(String userEmail) {
        Customer customer = customerRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        return reservationRepository.findByCustomerId(customer.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse createReservation(CreateReservationRequest request, String userEmail) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));

        LocalTime requestTime = request.getReservationTime().toLocalTime();
        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();

        if (requestTime.isBefore(open)
                || requestTime.isAfter(close.minusHours(BusinessConstants.LAST_SEATING_BUFFER_HOURS))) {
            throw new BadRequestException(
                    "Restaurant is closed at the selected time. Opening hours: " + open + " - " + close);
        }

        Customer customer = customerRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        RestaurantTable selectedTable = findAvailableTable(restaurant.getId(), request);

        Reservation reservation = new Reservation();
        reservation.setTable(selectedTable);
        reservation.setCustomer(customer);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);
        Reservation savedReservation = reservationRepository.save(reservation);
        return convertToResponse(savedReservation);
    }

    private boolean isTableAvailable(Long tableId, LocalDateTime start, LocalDateTime end) {
        LocalDateTime startOfDay = start.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = LocalDateTime.of(start.toLocalDate(), LocalTime.MAX);

        List<Reservation> todaysReservations = reservationRepository
                .findByTableIdAndReservationTimeBetweenAndStatusNot(
                        tableId, startOfDay, endOfDay, ReservationStatus.CANCELLED);

        for (Reservation existing : todaysReservations) {
            LocalDateTime existingStart = existing.getReservationTime();
            LocalDateTime existingEnd = existingStart.plusHours(BusinessConstants.DINING_DURATION_HOURS);

            if (start.isBefore(existingEnd) && end.isAfter(existingStart)) {
                return false;
            }
        }
        return true;
    }

    public ReservationResponse convertToResponse(Reservation reservation) {
        return new ReservationResponse(reservation.getId(), reservation.getTable().getRestaurant().getId(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getCustomer().getUserName(),
                reservation.getCustomer().getEmail(),
                reservation.getStatus(),
                reservation.getReservationTime(), reservation.getGuestCount(), reservation.getTable().getTableName(),
                reservation.getTable().getCapacity());
    }

    private RestaurantTable findAvailableTable(Long restaurantId, CreateReservationRequest request) {
        List<RestaurantTable> candidateTables = restaurantTableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(
                        restaurantId, request.getGuestCount());

        if (candidateTables.isEmpty()) {
            throw new ConflictException("No tables found with sufficient capacity");
        }

        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(BusinessConstants.DINING_DURATION_HOURS);

        for (RestaurantTable table : candidateTables) {
            if (isTableAvailable(table.getId(), startTime, endTime)) {
                return table;
            }
        }

        throw new ConflictException("All tables are booked for this time slot");
    }

    public void completeReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot complete a cancelled reservation");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);
    }
}
