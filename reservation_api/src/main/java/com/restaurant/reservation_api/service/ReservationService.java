package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;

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
        // 1. 验证客户是否存在
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        // 2. 验证餐厅是否存在
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // 3. 验证营业时间 (Business Rule: Opening hours)
        LocalTime requestTime = request.getReservationTime().toLocalTime();
        if (requestTime.isBefore(restaurant.getOpenTime()) || requestTime.isAfter(restaurant.getCloseTime())) {
            throw new BusinessException("Reservation time is outside of opening hours (" + 
                restaurant.getOpenTime() + " - " + restaurant.getCloseTime() + ")");
        }

        // 4. 自动分配桌子 (Business Rule: Capacity check & No double-booking)
        // 即使数据库返回的不是有序列表，下面的逻辑也能保证找到最优解
        List<RestaurantTable> candidates = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(
                restaurant.getId(), request.getGuestCount());

        if (candidates.isEmpty()) {
            throw new BusinessException("No tables available for this guest count.");
        }

        RestaurantTable selectedTable = null;
        
        // 假设每次预订占用 2 小时
        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(2);

        // --- 【修改开始】使用传统写法进行 Best Fit 查找 ---
        for (RestaurantTable table : candidates) {
            
            // 4.1 首先检查时间是否冲突
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(table.getId(), startTime, endTime);
            
            // 如果没有冲突（该桌子在时间上是可用的）
            if (conflicts.isEmpty()) {
                
                // 4.2 核心逻辑：择优录取
                // 情况 A: 还没有选定任何桌子 (selectedTable == null) -> 当前这张暂时是最好的
                // 情况 B: 当前这张桌子的容量 < 之前选定桌子的容量 -> 当前这张更节省资源，替换掉之前的
                if (selectedTable == null || table.getCapacity() < selectedTable.getCapacity()) {
                    selectedTable = table;
                }
            }
        }
        // --- 【修改结束】 ---

        if (selectedTable == null) {
            throw new BusinessException("No tables available for the selected time slot.");
        }

        // 5. 保存预订
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(selectedTable);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING); // 初始状态

        return reservationRepository.save(reservation);
    }
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        
        // Business Rule: Cancellation rules
        if (reservation.getStatus() != ReservationStatus.PENDING && reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Only PENDING or CONFIRMED reservations can be cancelled.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
    
    public List<Reservation> getCustomerReservations(Long customerId) {
        // 验证客户是否存在
        if (!customerRepository.existsById(customerId)) {
             throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepository.findByCustomer_Id(customerId);
    }
    @Transactional
    public void completeReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Cannot complete a cancelled reservation.");
        }
        
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);
    }
    
}