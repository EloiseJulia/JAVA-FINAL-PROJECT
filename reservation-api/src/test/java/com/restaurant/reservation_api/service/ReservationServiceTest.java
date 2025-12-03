package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // 启用 Mockito
@SuppressWarnings("null")
class ReservationServiceTest {

    @Mock // 模拟 Repository (不连接真实数据库)
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks // 把模拟的 Repository 注入到 Service 中
    private ReservationService reservationService;

    // 预设的测试数据
    private Customer mockCustomer;
    private RestaurantTable mockTable;
    private Restaurant mockRestaurant;
    private CreateReservationRequest mockRequest;

    @BeforeEach
    void setUp() {
        // 准备基础数据
        mockCustomer = new Customer();
        mockCustomer.setId(1L);

        mockRestaurant = new Restaurant();
        mockRestaurant.setOpenTime(LocalTime.of(10, 0));
        mockRestaurant.setCloseTime(LocalTime.of(22, 0));

        mockTable = new RestaurantTable();
        mockTable.setId(1L);
        mockTable.setCapacity(4);
        mockTable.setRestaurant(mockRestaurant);

        mockRequest = new CreateReservationRequest();
        mockRequest.setCustomerId(1L);
        mockRequest.setTableId(1L);
        mockRequest.setGuestCount(2);
        mockRequest.setDateTime(LocalDateTime.of(2025, 12, 25, 18, 0));
    }

    // ✅ 测试 1: 成功创建预约 (Happy Path)
    @Test
    void createReservation_Success() {
        // Given (准备环境)
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        // 模拟没有冲突
        when(reservationRepository.findConflictingReservations(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        // 模拟保存成功
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When (执行动作)
        Reservation result = reservationService.createReservation(mockRequest);

        // Then (验证结果)
        assertNotNull(result);
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class)); // 验证 save 方法被调用了一次
    }

    // ✅ 测试 2: 失败 - 找不到客户 (Customer Not Found)
    @Test
    void createReservation_CustomerNotFound() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    // ✅ 测试 3: 失败 - 人数超标 (Capacity Exceeded)
    @Test
    void createReservation_CapacityExceeded() {
        // Given
        mockTable.setCapacity(2); // 桌子只能坐2人
        mockRequest.setGuestCount(4); // 来了4人
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("capacity exceeded"));
    }

    // ✅ 测试 4: 失败 - 餐厅未营业 (Outside Opening Hours)
    @Test
    void createReservation_RestaurantClosed() {
        // Given
        mockRequest.setDateTime(LocalDateTime.of(2025, 12, 25, 23, 0)); // 晚上11点 (22:00关门)

        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("Restaurant is closed"));
    }

    // ✅ 测试 5: 失败 - 时间冲突 (Double Booking / Conflict)
    @Test
    void createReservation_ConflictDetected() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        
        // 模拟数据库里已经有了一个冲突的预约
        when(reservationRepository.findConflictingReservations(any(), any(), any(), any()))
                .thenReturn(List.of(new Reservation()));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("already booked"));
    }
}