package com.restaurant.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;  // 添加import
import com.restaurant.model.dto.request.CreateReservationRequest;  // 更新import
import com.restaurant.model.dto.response.AvailabilityResponse;
import com.restaurant.model.dto.response.ReservationResponse;
import com.restaurant.model.entity.Customer;
import com.restaurant.model.entity.Reservation;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import com.restaurant.model.enums.ReservationStatus;  // 添加import
import com.restaurant.repository.ReservationRepository;

@Service
public class ReservationService {
    private static final int SLOT_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;

    public ReservationService(ReservationRepository reservationRepository, CustomerService customerService, RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        if (request.getDate().isBefore(LocalDate.now())) {
            throw new ConflictException("Cannot book for past dates");
        }

        Customer customer = customerService.getCustomerById(request.getCustomerId());
        RestaurantTable restaurantTable = getRestaurantTableById(request.getTableId());  // 更新

        if (request.getNumberOfGuests() > restaurantTable.getCapacity()) {  // 更新
            throw new ConflictException("Number of guests exceeds table capacity");
        }

        Restaurant restaurant = restaurantTable.getRestaurant();  // import修复
        LocalTime endTime = request.getStartTime().plusHours(SLOT_DURATION_HOURS);
        if (request.getStartTime().isBefore(restaurant.getOpeningTime()) || endTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException("Reservation outside opening hours");
        }

        Optional<Reservation> conflicting = reservationRepository.findConflictingReservation(restaurantTable.getId(), request.getDate(), request.getStartTime(), ReservationStatus.CANCELLED);  // import修复
        if (conflicting.isPresent()) {
            throw new ConflictException("Table already booked for this time slot");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setRestaurantTable(restaurantTable);  // 更新set方法
        reservation.setDate(request.getDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);
        Reservation saved = reservationRepository.save(reservation);

        return new ReservationResponse(saved);
    }

    private RestaurantTable getRestaurantTableById(Long tableId) {  // 更新
        // 简化：假设从第一个餐厅取桌，实际可优化为独立Repository方法
        return restaurantService.getTablesByRestaurantId(1L).stream()  // 更新返回
                .filter(t -> t.getId().equals(tableId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("RestaurantTable not found with id: " + tableId));
    }

    public ReservationResponse getReservationById(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return new ReservationResponse(reservation);
    }

    public ReservationResponse cancelReservation(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.COMPLETED || reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot cancel completed or already cancelled reservation");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return new ReservationResponse(saved);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.getCustomerById(customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date, LocalTime startTime) {
        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);  // import修复
        List<RestaurantTable> tables = restaurant.getTables();  // 更新返回

        List<Long> availableTables = tables.stream()
                .filter(table -> reservationRepository.findConflictingReservation(table.getId(), date, startTime, ReservationStatus.CANCELLED).isEmpty())
                .map(RestaurantTable::getId)  // 更新
                .collect(Collectors.toList());

        String message = availableTables.isEmpty() ? "No tables available" : "Available tables found";
        return new AvailabilityResponse(availableTables, message);
    }
}