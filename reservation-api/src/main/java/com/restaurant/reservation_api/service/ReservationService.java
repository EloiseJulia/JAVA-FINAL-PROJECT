package com.restaurant.reservation_api.service;
import java.util.Objects;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    // 构造函数注入 (比 @Autowired 更好，符合 Clean Code)
    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional // 保证事务，要么全成功，要么全失败
    public Reservation createReservation(CreateReservationRequest request) {
        // 1. 查找 Customer (找不到就报错 404)
        Customer customer = customerRepository.findById(Objects.requireNonNull(request.getCustomerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        // 2. 查找 Table (找不到就报错 404)
        RestaurantTable table = tableRepository.findById(Objects.requireNonNull(request.getTableId()))
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + request.getTableId()));

        // 3. 校验人数限制 (Capacity check)
        if (request.getGuestCount() > table.getCapacity()) {
            throw new BusinessException("Table capacity exceeded. Max capacity is " + table.getCapacity());
        }

        // 4. 校验营业时间 (Opening hours respected)
        // 获取预定时间的 LocalTime 部分
        var requestTime = request.getDateTime().toLocalTime();
        var restaurant = table.getRestaurant();
        if (requestTime.isBefore(restaurant.getOpenTime()) || requestTime.isAfter(restaurant.getCloseTime())) {
            throw new BusinessException("Restaurant is closed at this time. Open: " + restaurant.getOpenTime() + " - " + restaurant.getCloseTime());
        }

        // 5. 校验是否有冲突 (No double-booking)
        // 使用我们在 Repository 里写的那个“简单方法”
        List<Reservation> conflicts = reservationRepository.findByTableIdAndDateTimeAndStatusNot(
                request.getTableId(),
                request.getDateTime(),
                ReservationStatus.CANCELLED
        );

        if (!conflicts.isEmpty()) {
            throw new BusinessException("This table is already booked for the selected time.");
        }

        // 6. 一切正常，保存预定！
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDateTime(request.getDateTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING); // 初始状态为 PENDING

        return reservationRepository.save(reservation);
    }
}