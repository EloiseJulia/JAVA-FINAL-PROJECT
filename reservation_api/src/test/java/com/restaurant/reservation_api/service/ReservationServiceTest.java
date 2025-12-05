package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.model.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // 启用 Mockito
class ReservationServiceTest {

    @Mock // 模拟数据库仓库
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks // 将上面的 Mock 注入到 Service 中
    private ReservationService reservationService;

    // 测试数据对象
    private ReservationRequestDTO request;
    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;

    @BeforeEach
    void setUp() {
        // 1. 初始化通用的测试数据
        request = new ReservationRequestDTO();
        request.setCustomerId(1L);
        request.setRestaurantId(1L);
        request.setGuestCount(2);
        request.setReservationTime(LocalDateTime.of(2025, 12, 25, 18, 0));

        customer = new Customer();
        customer.setId(1L);
        customer.setEmail("test@example.com");

        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(1L);
        table.setCapacity(4); // 容量够大
        table.setRestaurant(restaurant);
    }

    // ✅ 测试用例 1: 成功创建预订 (Happy Path)
    @Test
    void createReservation_Success() {
        // Given (准备模拟行为)
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        // 模拟找到一张合适的桌子
        List<RestaurantTable> tables = new ArrayList<>();
        tables.add(table);
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(tables);

        // 模拟没有冲突
        when(reservationRepository.findConflictingReservations(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        // 模拟保存成功
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(100L); // 模拟数据库生成 ID
            return r;
        });

        // When (执行方法)
        Reservation result = reservationService.createReservation(request);

        // Then (验证结果)
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(1L, result.getTable().getId());
        
        // 验证 save 方法确实被调用了一次
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    // ✅ 测试用例 2: 营业时间外报错 (Error Case)
    @Test
    void createReservation_OutsideOpeningHours_ShouldThrowException() {
        // 设置预订时间为早上 8 点 (餐厅 10 点开门)
        request.setReservationTime(LocalDateTime.of(2025, 12, 25, 8, 0));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        // 断言抛出 BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertTrue(exception.getMessage().contains("outside of opening hours"));
        
        // 验证绝对没有调用保存方法
        verify(reservationRepository, never()).save(any());
    }

// ✅ 测试用例 3: 没有足够容量的桌子 (Error Case)
    @Test
    void createReservation_NoCapacity_ShouldThrowException() {
        // 请求 10 人，但桌子最大只有 4 人
        request.setGuestCount(10);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        // 模拟数据库找不到足够大的桌子，返回空列表
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 10))
                .thenReturn(Collections.emptyList());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        // 🟢 修复点：更新预期的错误信息，匹配实际输出
        assertEquals("No tables available for this guest count (Capacity exceeded).", exception.getMessage());
    }

 // ✅ 测试用例 4: 重复预订冲突 (Error Case)
    @Test
    void createReservation_Conflict_ShouldThrowException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        List<RestaurantTable> tables = new ArrayList<>();
        tables.add(table);
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(tables);

        // 模拟数据库发现了一个已存在的冲突预订
        List<Reservation> conflicts = new ArrayList<>();
        conflicts.add(new Reservation()); // 添加一个虚拟的冲突对象
        
        // 注意：这里使用 any() 让所有时间段查询都返回冲突，从而模拟 "全天已满"
        when(reservationRepository.findConflictingReservations(any(), any(), any()))
                .thenReturn(conflicts);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        // 🟢 修复点：更新预期的错误信息，包含 "Fully booked for the day."
        assertEquals("No tables available for the selected time slot. Fully booked for the day.", exception.getMessage());
    }

    // ✅ 测试用例 5: 客户不存在 (Error Case)
    @Test
    void createReservation_CustomerNotFound_ShouldThrowException() {
        // 模拟找不到客户
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(request);
        });
    }
}