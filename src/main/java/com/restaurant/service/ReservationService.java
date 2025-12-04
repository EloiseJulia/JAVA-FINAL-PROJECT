package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.BusinessException;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.entity.User;
import com.restaurant.model.entity.DiningTable;
import com.restaurant.model.entity.Reservation;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.repository.UserRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final DiningTableRepository diningTableRepository;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository,
            RestaurantRepository restaurantRepository,
            UserRepository userRepository,
            DiningTableRepository diningTableRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.diningTableRepository = diningTableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request, Long userId) {
        validateReservationRequest(request);

        User user = findUserById(userId);
        DiningTable table = findTableById(request.getTableId());
        Restaurant restaurant = findRestaurantById(request.getRestaurantId());

        validateRestaurantOwnership(table, restaurant);
        validateRestaurantHours(restaurant, request);
        validateNoPastReservation(request);
        validateTableCapacity(table, request.getNumberOfGuests());
        validateTableAvailability(table, request);

        Reservation reservation = new Reservation(
                request.getReservationDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getNumberOfGuests(),
                request.getSpecialRequests(),
                ReservationStatus.PENDING,
                user,
                table);

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return mapToReservationResponse(reservation);
    }

    public List<ReservationResponse> getReservationsByUser(Long userId) {
        findUserById(userId);
        return reservationRepository.findByUserIdAndStatusNotOrderByReservationDateDescStartTimeDesc(
                userId, ReservationStatus.CANCELLED).stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getReservationsByRestaurant(Long restaurantId) {
        findRestaurantById(restaurantId);
        return reservationRepository.findByTableRestaurantId(restaurantId)
                .stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservationById(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessException("Only PENDING reservations can be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id, Long userId) {
        Reservation reservation = findReservationById(id);

        if (!reservation.getUser().getId().equals(userId)) {
            throw new BusinessException("You can only cancel your own reservations");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel a completed reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    @Transactional
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = findReservationById(id);

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Only CONFIRMED reservations can be completed");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }

    public List<DiningTable> findAvailableTables(Long restaurantId, LocalDate date,
            LocalTime startTime, LocalTime endTime,
            Integer guests) {
        List<DiningTable> allTables = diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(
                restaurantId, guests);

        return allTables.stream()
                .filter(table -> isTableAvailable(table, date, startTime, endTime))
                .collect(Collectors.toList());
    }

    private boolean isTableAvailable(DiningTable table, LocalDate date,
            LocalTime startTime, LocalTime endTime) {
        return !reservationRepository
                .existsByTableIdAndReservationDateAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNot(
                        table.getId(), date, endTime, startTime, ReservationStatus.CANCELLED);
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getStartTime().isAfter(request.getEndTime()) ||
                request.getStartTime().equals(request.getEndTime())) {
            throw new ValidationException("Start time must be before end time");
        }

        long durationHours = java.time.Duration.between(request.getStartTime(), request.getEndTime()).toHours();
        if (durationHours < 1 || durationHours > 4) {
            throw new ValidationException("Reservation duration must be between 1 and 4 hours");
        }
    }

    private void validateRestaurantOwnership(DiningTable table, Restaurant restaurant) {
        if (!table.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ValidationException("Table does not belong to the specified restaurant");
        }
    }

    private void validateRestaurantHours(Restaurant restaurant, CreateReservationRequest request) {
        if (request.getStartTime().isBefore(restaurant.getOpeningTime()) ||
                request.getEndTime().isAfter(restaurant.getClosingTime())) {
            throw new BusinessException("Reservation time must be within restaurant opening hours: " +
                    restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }
    }

    private void validateNoPastReservation(CreateReservationRequest request) {
        LocalDateTime reservationDateTime = LocalDateTime.of(request.getReservationDate(), request.getStartTime());
        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot make reservations in the past");
        }
    }

    private void validateTableCapacity(DiningTable table, Integer guests) {
        if (guests > table.getCapacity()) {
            throw new ValidationException("Number of guests exceeds table capacity. Maximum: " + table.getCapacity());
        }
    }

    private void validateTableAvailability(DiningTable table, CreateReservationRequest request) {
        boolean conflict = reservationRepository
                .existsByTableIdAndReservationDateAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNot(
                        table.getId(),
                        request.getReservationDate(),
                        request.getEndTime(),
                        request.getStartTime(),
                        ReservationStatus.CANCELLED);

        if (conflict) {
            throw new ConflictException("This table is already booked for the selected time slot");
        }
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private DiningTable findTableById(Long id) {
        return diningTableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setStartTime(reservation.getStartTime());
        response.setEndTime(reservation.getEndTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setSpecialRequests(reservation.getSpecialRequests());
        response.setStatus(reservation.getStatus());
        response.setUserId(reservation.getUser().getId());
        response.setUserName(reservation.getUser().getFullName());
        response.setTableId(reservation.getTable().getId());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setRestaurantId(reservation.getTable().getRestaurant().getId());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        return response;
    }
}