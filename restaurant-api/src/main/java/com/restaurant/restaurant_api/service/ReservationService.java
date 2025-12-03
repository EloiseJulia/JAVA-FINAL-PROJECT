package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.ReservationResponse;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.util.TimeSlotHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerService customerService,
            RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerService.getCustomerById(request.customerId());
        ReservationTable table = restaurantService.getTableById(request.tableId());
        Restaurant restaurant = table.getRestaurant();

        if (request.reservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation time cannot be in the past");
        }

        if (request.numberOfGuests() > table.getCapacity()) {
            throw new ValidationException(
                    "Number of guests (" + request.numberOfGuests() +
                            ") exceeds table capacity (" + table.getCapacity() + ")");
        }

        LocalTime reservationTime = request.reservationTime().toLocalTime();
        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(
                    "Reservation time must be between " +
                            restaurant.getOpeningTime() + " and " + restaurant.getClosingTime());
        }

        LocalDateTime slotStart = TimeSlotHelper.roundDownToNearestHour(request.reservationTime(), 2);
        LocalDateTime slotEnd = slotStart.plusHours(2);

        System.out.println("Checking conflict for table " + table.getId() +
                " between " + slotStart + " and " + slotEnd);

        boolean hasConflict = reservationRepository.existsByTableAndTimeOverlap(
                table.getId(), slotStart, slotEnd);
        if (hasConflict) {
            throw new ConflictException("Table is already booked for this time slot");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(slotStart); // 存对齐后的时间
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation = reservationRepository.save(reservation);

        System.out.println("Conflict detected: " + hasConflict); // 查看控制台输出

        if (hasConflict) {
            throw new ConflictException("Table already booked for this time slot");
        }

        return toResponse(reservation);
    }

    public ReservationResponse getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return toResponse(reservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        customerService.getCustomerById(customerId); // 确保客户存在
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                reservation.getCustomer().getName(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getTable().getTableNumber());
    }
}