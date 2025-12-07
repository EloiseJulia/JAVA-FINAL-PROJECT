package com.restaurant.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.model.Reservation;
import com.restaurant.model.Customer;
import com.restaurant.model.Table;
import com.restaurant.model.Restaurant;
import com.restaurant.model.ReservationStatus;
import jakarta.validation.ValidationException;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;


    public Reservation createReservation(Long customerId,
                                         Long tableId,
                                         LocalDateTime reservationTime,
                                         int guests) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new RuntimeException("Table not found"));

        Restaurant restaurant = table.getRestaurant();
        if (restaurant == null) {
            throw new RuntimeException("Table does not belong to a restaurant");
        }

        if (guests <= 0) {
            throw new RuntimeException("Guests must be > 0");
        }

        if (guests > table.getCapacity()) {
            throw new RuntimeException("Guests exceed table capacity");
        }

        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot make reservation in the past");
        }

        LocalTime startTime = reservationTime.toLocalTime();
        if (startTime.isBefore(restaurant.getOpeningTime())
                || startTime.isAfter(restaurant.getClosingTime())) {
            throw new RuntimeException("Reservation time outside open hours");
        }

        LocalDateTime start = reservationTime;
        LocalDateTime end = reservationTime.plusHours(2);

        List<Reservation> conflicts =
                reservationRepository.findOverlappingReservations(tableId, start, end);

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Table already booked");
        }

        Reservation r = new Reservation();
        r.setCustomer(customer);
        r.setTable(table);
        r.setGuests(guests);
        r.setReservationTime(reservationTime);
        r.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(r);
    }




    public Reservation cancelReservation(Long reservationId) {

        // 1. 找到预订
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
    
        // 2. 检查是否已无法取消
        ReservationStatus status = reservation.getStatus();
        if (status == ReservationStatus.CANCELLED) {
            throw new RuntimeException("Reservation already cancelled");
        }
        if (status == ReservationStatus.COMPLETED) {
            throw new RuntimeException("Completed reservations cannot be cancelled");
        }
    
        // 3. 允许取消的状态：PENDING、CONFIRMED
        reservation.setStatus(ReservationStatus.CANCELLED);
    
        // 4. 保存
        return reservationRepository.save(reservation);
    }
    
    
    public Reservation confirmReservation(Long reservationId) {

        // 1. 找到预订
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
    
        // 2. 只有等待中 (PENDING) 才能确认
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new RuntimeException("Only pending reservations can be confirmed");
        }
    
        // 3. 改为已确认
        reservation.setStatus(ReservationStatus.CONFIRMED);
    
        // 4. 保存
        return reservationRepository.save(reservation);
    }
    
    public Reservation completeReservation(Long reservationId) {

        // 1. 找到预订
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
    
        // 2. 必须是已确认的预订才能完成
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new RuntimeException("Only confirmed reservations can be completed");
        }
    
        // 3. 设置状态为完成
        reservation.setStatus(ReservationStatus.COMPLETED);
    
        // 4. 保存
        return reservationRepository.save(reservation);
    }
    
    public List<Reservation> getReservationsByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }
    
    public List<Table> checkAvailability(Long restaurantId, LocalDateTime reservationTime, int guests) {

    Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new RuntimeException("Restaurant not found"));

    // 1. 所有餐厅桌子
    List<Table> allTables = tableRepository.findByRestaurantId(restaurantId);

    // 2. 时间段
    LocalDateTime start = reservationTime;
    LocalDateTime end = reservationTime.plusHours(2); // 默认预订 2 小时

    // 3. 已被预订的桌子
    List<Long> bookedTableIds = reservationRepository.findBookedTableIds(restaurantId, start, end);

    // 4. 筛选未被预订且满足人数的桌子
    return allTables.stream()
            .filter(t -> !bookedTableIds.contains(t.getId()) && t.getCapacity() >= guests)
            .collect(Collectors.toList());
}

}
