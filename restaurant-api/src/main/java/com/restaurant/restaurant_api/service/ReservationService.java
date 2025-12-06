package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.NotFoundException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    private static final int DINING_DURATION_MINUTES = 120; 

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              TableRepository tableRepository,
                              CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    public Reservation createReservation(Long customerId, Long tableId, LocalDateTime reservationTime, int numberOfGuests) {
        // 1. 基础校验
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot book in the past");
        }

        // 2. 获取实体
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
        DiningTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Table not found: " + tableId));

        // 3. 业务规则校验
        validateCapacity(table, numberOfGuests);
        validateRestaurantHours(table.getRestaurant(), reservationTime);
        checkAvailability(table.getId(), reservationTime);

        // 4. 保存
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(reservationTime);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }

    // --- 辅助私有方法 ---

    private void validateCapacity(DiningTable table, int guests) {
        if (guests > table.getCapacity()) {
            throw new ConflictException("Table capacity exceeded. Max: " + table.getCapacity());
        }
    }

    private void validateRestaurantHours(Restaurant restaurant, LocalDateTime reservationTime) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        
        LocalTime bookingTime = reservationTime.toLocalTime();
        LocalTime endTime = bookingTime.plusMinutes(DINING_DURATION_MINUTES);

        boolean isCrossMidnight = closing.isBefore(opening); 
        boolean isValid;

        if (isCrossMidnight) {
            boolean inEvening = !bookingTime.isBefore(opening);
            boolean inMorning = !bookingTime.isAfter(closing) && !endTime.isAfter(closing);
            isValid = inEvening || inMorning;
        } else {
            isValid = !bookingTime.isBefore(opening) && !endTime.isAfter(closing);
        }

        if (!isValid) {
            throw new ConflictException("Restaurant is closed at selected time");
        }
    }

    private void checkAvailability(Long tableId, LocalDateTime startTime) {
        // 计算时间窗口：
        // 如果新预订是 14:00 - 16:00
        // 那么任何开始时间在 12:00 (14:00-120m) 到 16:00 (14:00+120m) 之间的已有预订都会冲突
        LocalDateTime endTime = startTime.plusMinutes(DINING_DURATION_MINUTES);
        LocalDateTime earliestStartTime = startTime.minusMinutes(DINING_DURATION_MINUTES);
        
        int conflictCount = reservationRepository.countConflictingReservations(tableId, earliestStartTime, endTime);
        
        if (conflictCount > 0) {
            throw new ConflictException("Table is already fully booked for this time slot");
        }
    }


    @Transactional(readOnly = true)
    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
    }

    public Reservation cancelReservation(Long id) {
        Reservation r = findById(id);
        
        if (r.getStatus() == ReservationStatus.CANCELLED) {
            return r; 
        }
        
        if (r.getStatus() != ReservationStatus.PENDING && r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled");
        }
        
        r.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(r);
    }

    @Transactional(readOnly = true)
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Reservation> findByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer not found: " + customerId);
        }
        return reservationRepository.findByCustomerId(customerId);
    }
    
    public Reservation changeStatus(Long reservationId, ReservationStatus newStatus) {
        Reservation r = findById(reservationId);
        if (r.getStatus() == ReservationStatus.COMPLETED || r.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot change status of a completed or cancelled reservation");
        }
        r.setStatus(newStatus);
        return reservationRepository.save(r);
    }
}