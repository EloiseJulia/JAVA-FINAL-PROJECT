package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private static final int DEFAULT_DINING_DURATION_HOURS = 2; // 标准用餐时长
    private static final int SUGGESTION_INTERVAL_MINUTES = 30;  // 智能建议的时间间隔
    private static final int LAST_ORDER_BUFFER_HOURS = 2;       // 关门前多久停止接客

    // ==========================================
    // ✅ 2. 定义错误信息常量 (Magic Strings)
    // ==========================================
    private static final String MSG_CUSTOMER_NOT_FOUND = "Customer not found";
    private static final String MSG_RESTAURANT_NOT_FOUND = "Restaurant not found";
    private static final String MSG_CAPACITY_EXCEEDED = "No tables available for this guest count (Capacity exceeded).";
    private static final String MSG_NO_TABLES_FOUND = "No tables available for the selected time slot.";
    private static final String MSG_TRY_THESE_TIMES = " Try these available times: ";
    private static final String MSG_FULLY_BOOKED = " Fully booked for the day.";
    private static final String MSG_OUTSIDE_HOURS = "Reservation time is outside of opening hours "; // 使用格式化占位符

    // 构造函数注入所有依赖
    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }


@Transactional
    public Reservation createReservation(ReservationRequestDTO request) {
        Restaurant restaurant = getRestaurantOrThrow(request.getRestaurantId());
        Customer customer = getCustomerOrThrow(request.getCustomerId());
        
        validateReservationRules(restaurant, request);

        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(DEFAULT_DINING_DURATION_HOURS);
        RestaurantTable selectedTable = findBestFitTable(restaurant.getId(), request.getGuestCount(), startTime, endTime);

        if (selectedTable == null) {
            throwHandlingNoTableFound(restaurant, request);
        }

        return saveNewReservation(customer, selectedTable, request);
    }

    private RestaurantTable findBestFitTable(Long restaurantId, int guestCount, LocalDateTime start, LocalDateTime end) {
        List<RestaurantTable> candidates = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(
                restaurantId, guestCount);
        if (candidates.isEmpty()) {
            throw new BusinessException(MSG_CAPACITY_EXCEEDED);
        }
        RestaurantTable bestTable = null;
        for (RestaurantTable table : candidates) {
            if (reservationRepository.findConflictingReservations(table.getId(), start, end).isEmpty()) {
                if (bestTable == null || table.getCapacity() < bestTable.getCapacity()) {
                    bestTable = table;
                }
            }
        }
        return bestTable;
    }

    private void throwHandlingNoTableFound(Restaurant restaurant, ReservationRequestDTO request) {
        List<LocalTime> suggestions = findAvailableTimeSlots(
                restaurant.getId(), 
                request.getReservationTime().toLocalDate(), 
                request.getGuestCount()
        );
        
        String msg = MSG_NO_TABLES_FOUND;
        if (!suggestions.isEmpty()) {
            msg += MSG_TRY_THESE_TIMES + suggestions.toString();
        } else {
            msg += MSG_FULLY_BOOKED;
        }
        throw new BusinessException(msg);
    }

    private void validateReservationRules(Restaurant restaurant, ReservationRequestDTO request) {
        LocalTime time = request.getReservationTime().toLocalTime();
        if (time.isBefore(restaurant.getOpenTime()) || time.isAfter(restaurant.getCloseTime())) {
            throw new BusinessException(MSG_OUTSIDE_HOURS + 
                restaurant.getOpenTime() + " - " + restaurant.getCloseTime() + ")");
        }
    }

    private Reservation saveNewReservation(Customer customer, RestaurantTable table, ReservationRequestDTO request) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    private Restaurant getRestaurantOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESTAURANT_NOT_FOUND));
    }

    private Customer getCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_CUSTOMER_NOT_FOUND));
    }


    public List<LocalTime> findAvailableTimeSlots(Long restaurantId, LocalDate date, int guestCount) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESTAURANT_NOT_FOUND));

        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(
                restaurantId, guestCount);

        if (suitableTables.isEmpty()) {
            return new ArrayList<>();
        }
        return scanForAvailableSlots(restaurant, suitableTables, date);
    }


    private List<LocalTime> scanForAvailableSlots(Restaurant restaurant, List<RestaurantTable> tables, LocalDate date) {
        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime scanTime = restaurant.getOpenTime();
        LocalTime lastOrderTime = restaurant.getCloseTime().minusHours(LAST_ORDER_BUFFER_HOURS);

        while (!scanTime.isAfter(lastOrderTime)) {
            LocalDateTime start = LocalDateTime.of(date, scanTime);
            LocalDateTime end = start.plusHours(DEFAULT_DINING_DURATION_HOURS);

            if (isAnyTableFree(tables, start, end)) {
                availableSlots.add(scanTime);
            }
            scanTime = scanTime.plusMinutes(SUGGESTION_INTERVAL_MINUTES);
        }
        return availableSlots;
    }


    private boolean isAnyTableFree(List<RestaurantTable> tables, LocalDateTime start, LocalDateTime end) {
        for (RestaurantTable table : tables) {
            if (reservationRepository.findConflictingReservations(table.getId(), start, end).isEmpty()) {
                return true;
            }
        }
        return false;
    }
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        if (reservation.getStatus() != ReservationStatus.PENDING && reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Only PENDING or CONFIRMED reservations can be cancelled.");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
    
    public List<Reservation> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
             throw new ResourceNotFoundException(MSG_CUSTOMER_NOT_FOUND);
        }
        return reservationRepository.findByCustomer_Id(customerId);
    }

@Transactional
    public void completeReservation(Long id) {
        Reservation reservation = getReservationById(id);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Only CONFIRMED reservations can be completed.");
        }
        
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);
    }

    @Transactional
    public void confirmReservation(Long id) {
        Reservation reservation = getReservationById(id);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessException("Only PENDING reservations can be confirmed.");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);
    }
    
}