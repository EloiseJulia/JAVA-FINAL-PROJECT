package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.NotFoundException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.repository.TableRepository;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    private static final long RESERVATION_DURATION_MINUTES = 120; // 2 hours

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              TableRepository tableRepository,
                              CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * 创建预订
     */
    public Reservation createReservation(Long customerId, Long tableId, LocalDateTime reservationTime, int numberOfGuests) {
        if (reservationTime == null) {
            throw new IllegalArgumentException("reservationTime is required");
        }
        if (numberOfGuests <= 0) {
            throw new IllegalArgumentException("numberOfGuests must be positive");
        }

        var customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
        var table = tableRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Table not found: " + tableId));

        // 时间不得为过去或当前时刻
        LocalDateTime now = LocalDateTime.now();
        if (!reservationTime.isAfter(now)) {
            throw new ConflictException("Cannot create reservation in the past or at current time");
        }

        // 容量检查
        if (numberOfGuests > table.getCapacity()) {
            throw new ConflictException("Number of guests exceeds table capacity: " + table.getCapacity());
        }

        // 获取餐厅（必须存在）
        Restaurant restaurant = table.getRestaurant();
        if (restaurant == null || restaurant.getId() == null) {
            throw new NotFoundException("Restaurant not found for table: " + tableId);
        }

        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();

        LocalTime startLocal = reservationTime.toLocalTime();
        LocalTime endLocal = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES).toLocalTime();

        boolean crossesMidnight = closing.isBefore(opening);
        boolean withinHours;
        if (crossesMidnight) {
            // opening .. 23:59 and 00:00 .. closing
            withinHours = !startLocal.isBefore(opening) || !endLocal.isAfter(closing);
        } else {
            withinHours = !startLocal.isBefore(opening) && !endLocal.isAfter(closing);
        }
        if (!withinHours) {
            throw new ConflictException("Reservation time must be within restaurant opening hours: " + opening + " - " + closing);
        }

        // 查询可能冲突的预订（基于窗口），并在 Java 中精确判断重叠
        LocalDateTime windowStart = reservationTime.minusMinutes(RESERVATION_DURATION_MINUTES);
        LocalDateTime windowEnd = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES);
        List<Reservation> nearby = reservationRepository.findByTableIdAndReservationTimeBetween(tableId, windowStart, windowEnd);

        long newStart = reservationTime.atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
        long newEnd = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES).atZone(java.time.ZoneId.systemDefault()).toEpochSecond();

        boolean conflict = nearby.stream().anyMatch(existing -> {
            if (existing.getReservationTime() == null) return false;
            long existStart = existing.getReservationTime().atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
            long existEnd = existing.getReservationTime().plusMinutes(RESERVATION_DURATION_MINUTES).atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
            boolean overlap = existStart < newEnd && newStart < existEnd;
            return overlap && existing.getStatus() != ReservationStatus.CANCELLED;
        });

        if (conflict) {
            throw new ConflictException("Table is already booked for the requested time");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(reservationTime);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(ReservationStatus.PENDING);

        // 保存（createdAt / updatedAt 由 Hibernate 自动维护）
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation findById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));
    }

    /**
     * 取消预订（幂等）
     */
    public Reservation cancelReservation(Long reservationId) {
        Reservation r = findById(reservationId);

        if (r.getStatus() == ReservationStatus.CANCELLED) {
            return r; // 幂等
        }
        if (r.getStatus() != ReservationStatus.PENDING && r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(r);
    }

    @Transactional(readOnly = true)
    public List<Reservation> findByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer not found: " + customerId);
        }
        return reservationRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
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
