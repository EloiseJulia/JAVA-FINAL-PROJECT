package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.constant.SystemDefaults;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;

    public ReservationService(ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = getCustomer(request.getCustomerId());
        Restaurant restaurant = getRestaurant(request.getRestaurantId());

        validateReservationTime(request.getTime(), restaurant);

        // Find best-fit table based on capacity and availability
        DiningTable table = findAvailableTable(restaurant.getId(), request);

        Reservation reservation = new Reservation(
                request.getDate(),
                request.getTime(),
                request.getPartySize(),
                customer,
                table);

        return mapToResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.PENDING &&
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Cannot cancel a reservation that is already completed or cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToResponse(savedReservation);
    }

    public List<ReservationResponse> getCustomerHistory(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }

        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return mapToResponse(reservation);
    }

    // Check which time slots are available to book
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date, Integer partySize) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<DiningTable> suitableTables = diningTableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(restaurantId, partySize);

        if (suitableTables.isEmpty()) {
            return new AvailabilityResponse(restaurantId, date, new ArrayList<>());
        }

        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime lastSeatingTime = restaurant.getClosingTime().minusHours(SystemDefaults.DEFAULT_SLOT_DURATION);

        while (!currentTime.isAfter(lastSeatingTime)) {
            boolean isSlotAvailable = false;
            for (DiningTable suitableTable : suitableTables) {
                if (isTableAvailable(suitableTable, date, currentTime)) {
                    isSlotAvailable = true;
                    break;
                }
            }
            if (isSlotAvailable) {
                availableSlots.add(currentTime);
            }
            currentTime = currentTime.plusHours(SystemDefaults.DEFAULT_SLOT_DURATION);
        }
        return new AvailabilityResponse(restaurantId, date, availableSlots);
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private Restaurant getRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    private DiningTable findAvailableTable(Long restaurantId, CreateReservationRequest request) {
        List<DiningTable> suitableTables = diningTableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(restaurantId, request.getPartySize());

        if (suitableTables.isEmpty()) {
            throw new BadRequestException("No table found with sufficient capacity");
        }

        return suitableTables.stream()
                .filter(table -> isTableAvailable(table, request.getDate(), request.getTime()))
                .findFirst()
                .orElseThrow(() -> new ConflictException("No tables available for this time slot"));
    }

    private void validateReservationTime(LocalTime time, Restaurant restaurant) {
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        if (time.isBefore(openingTime)) {
            throw new BadRequestException("Reservation time is before opening time (" + openingTime + ")");
        }

        LocalTime estimatedEndTime = time.plusHours(SystemDefaults.DEFAULT_SLOT_DURATION);
        if (estimatedEndTime.isAfter(closingTime)) {
            throw new BadRequestException("Reservation exceeds closing time. Last seating is at " +
                    closingTime.minusHours(SystemDefaults.DEFAULT_SLOT_DURATION));
        }

        // Validate Fixed Time Slots (every 2 hours)
        long minutesSinceOpen = Duration.between(openingTime, time).toMinutes();
        long slotDurationMinutes = SystemDefaults.DEFAULT_SLOT_DURATION * 60;

        if (minutesSinceOpen % slotDurationMinutes != 0) {
            throw new BadRequestException("Reservations are only allowed every " +
                    SystemDefaults.DEFAULT_SLOT_DURATION + " hours starting from " + openingTime);
        }
    }

    private boolean isTableAvailable(DiningTable table, LocalDate date, LocalTime time) {
        return !reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                table.getId(),
                date,
                time,
                ReservationStatus.CANCELLED);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationDate(),
                reservation.getReservationTime(),
                reservation.getPartySize(),
                reservation.getStatus(),
                reservation.getCustomer().getName(),
                reservation.getTable().getTableNumber());
    }
}