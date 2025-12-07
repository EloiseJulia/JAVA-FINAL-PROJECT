package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.entity.*;
import com.restaurant.reservation.exception.ResourceConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.TableRepository;

import com.restaurant.reservation.entity.Customer;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.Restaurant;
import com.restaurant.reservation.entity.Table;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// 启用 Mockito 扩展
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private TableRepository tableRepository;

    // Mock RestaurantService
    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private ReservationService reservationService;

    // --- 通用测试数据 ---
    private Customer mockCustomer;
    private Table mockTable;
    private Restaurant mockRestaurant;
    private ReservationRequest validRequest;
    private LocalDate futureDate = LocalDate.now().plusDays(1);
    private LocalDate pastDate = LocalDate.now().minusDays(1);
    private LocalTime validTime = LocalTime.of(19, 0);

    @BeforeEach
    void setUp() {
        // 1. 设置餐厅 (营业时间 17:00 - 23:00)
        mockRestaurant = new Restaurant();
        mockRestaurant.setId(1L);
        mockRestaurant.setName("Test Restaurant Name");
        mockRestaurant.setOpenTime(LocalTime.of(17, 0));
        mockRestaurant.setCloseTime(LocalTime.of(23, 0));

        // 2. 设置桌位 (Capacity 4)
        mockTable = new Table();
        mockTable.setId(1L);
        mockTable.setCapacity(4);
        mockTable.setRestaurant(mockRestaurant); // 关联餐厅

        // 3. 设置顾客
        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setFirstName("Test");

        // 4. 设置一个有效的请求 DTO
        validRequest = new ReservationRequest();
        validRequest.setCustomerId(1L);
        validRequest.setTableId(1L);
        validRequest.setDate(futureDate);
        validRequest.setTime(validTime);
        validRequest.setGuests(2);
    }

    // =========================================================================
    // Test Case 1: 成功创建预订 (Happy Path)
    // =========================================================================
    @Test
    void shouldCreateReservationSuccessfully() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        // 模拟重复预订检查返回 false (即没有重复预订)
        when(reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                anyLong(), any(LocalDate.class), any(LocalTime.class), any(ReservationStatus.class)))
                .thenReturn(false);

        // 创建一个用于返回的 Reservation 实体
        Reservation savedReservation = new Reservation();
        savedReservation.setId(5L);
        savedReservation.setCustomer(mockCustomer);
        savedReservation.setTable(mockTable);

        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        var response = reservationService.createReservation(validRequest);

        assertNotNull(response);
        assertEquals(5L, response.getId());

        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    // Test Case 2: 失败：找不到资源 (ResourceNotFound)
    @Test
    void shouldThrowResourceNotFoundWhenCustomerDoesNotExist() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(validRequest));

        verify(tableRepository, never()).findById(anyLong());
    }

    // Test Case 3: 失败：容量不足 (Capacity Violation)
    @Test
    void shouldThrowValidationExceptionWhenGuestsExceedCapacity() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        validRequest.setGuests(5);

        assertThrows(ValidationException.class, () -> reservationService.createReservation(validRequest));

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    // Test Case 4: 失败：重复预订 (Double Booking)
    @Test
    void shouldThrowConflictExceptionWhenDoubleBookingOccurs() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        when(reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                anyLong(), any(LocalDate.class), any(LocalTime.class), any(ReservationStatus.class)))
                .thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> reservationService.createReservation(validRequest));

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    // =========================================================================
    // Test Case 5: 失败：预订过去日期 (Past Reservation)
    // =========================================================================
    @Test
    void shouldThrowValidationExceptionWhenReservationDateIsInThePast() {
        // 1. 设置过去日期
        validRequest.setDate(pastDate);

        // 2. 模拟依赖，确保能走到 service 内部的 validation rules
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        assertThrows(ValidationException.class, () -> reservationService.createReservation(validRequest));

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    // Test Case 6: 失败：不在营业时间 (Outside Operating Hours)
    @Test
    void shouldThrowValidationExceptionWhenReservationTimeIsOutsideOperatingHours() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        // 餐厅营业时间 17:00-23:00。 16:00 是无效时间。
        validRequest.setTime(LocalTime.of(16, 0));

        assertThrows(ValidationException.class, () -> reservationService.createReservation(validRequest));

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    // =========================================================================
    // Test Case 7: 成功取消预订 (Cancel Happy Path)
    // =========================================================================
    @Test
    void shouldCancelReservationSuccessfully() {
        Long reservationId = 1L;
        Reservation existingReservation = new Reservation();
        existingReservation.setId(reservationId);
        existingReservation.setStatus(ReservationStatus.PENDING);
        existingReservation.setReservationDate(futureDate);
        existingReservation.setCustomer(mockCustomer);
        existingReservation.setTable(mockTable);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(existingReservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = reservationService.cancelReservation(reservationId);

        assertNotNull(response);
        // ⭐️ 最终修正：删除 .name()，直接比较 Enum 类型
        assertEquals(ReservationStatus.CANCELLED, response.getStatus());

        verify(reservationRepository, times(1)).save(argThat(res -> res.getStatus() == ReservationStatus.CANCELLED));
    }

    // Test Case 8: 失败：取消已完成/取消的预订 (Invalid Status Transition)
    @Test
    void shouldThrowConflictExceptionWhenCancelingCompletedReservation() {
        Long reservationId = 1L;
        Reservation completedReservation = new Reservation();
        completedReservation.setId(reservationId);
        completedReservation.setStatus(ReservationStatus.COMPLETED); // 已完成状态
        completedReservation.setReservationDate(futureDate);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(completedReservation));

        assertThrows(ResourceConflictException.class, () -> reservationService.cancelReservation(reservationId));

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    // =========================================================================
    // Test Case 9: 成功：可用性查询 (Availability Check)
    // =========================================================================
    @Test
    void shouldReturnCorrectAvailability() {
        // 1. 准备 Mockito 行为 (Given)
        Long restaurantId = 1L;
        LocalDate checkDate = futureDate;

        // 模拟所有桌位 (3 张桌子)
        Table t1 = new Table();
        t1.setId(1L);
        t1.setTableNumber("T1");
        t1.setCapacity(4);
        t1.setRestaurant(mockRestaurant);
        Table t2 = new Table();
        t2.setId(2L);
        t2.setTableNumber("T2");
        t2.setCapacity(2);
        t2.setRestaurant(mockRestaurant);
        Table t3 = new Table();
        t3.setId(3L);
        t3.setTableNumber("T3");
        t3.setCapacity(6);
        t3.setRestaurant(mockRestaurant);

        // 确保 Restaurant 实体上有 Tables 集合
        mockRestaurant.setTables(List.of(t1, t2, t3));

        // 模拟已预订的记录 (19:00 有人预订了 T1)
        Reservation r1 = new Reservation();
        r1.setReservationTime(LocalTime.of(19, 0));
        r1.setTable(t1);
        r1.setStatus(ReservationStatus.PENDING);

        // 模拟 Repository 返回数据
        when(restaurantService.getById(restaurantId)).thenReturn(mockRestaurant);

        when(reservationRepository.findByTableRestaurantIdAndReservationDateAndStatusNot(
                anyLong(), eq(checkDate), eq(ReservationStatus.CANCELLED)))
                .thenReturn(List.of(r1));

        // 2. 调用服务方法 (When)
        var response = reservationService.checkAvailability(restaurantId, checkDate);

        // 3. 验证结果 (Then)
        assertNotNull(response);
        assertEquals(checkDate, response.getDate());
        assertEquals("Test Restaurant Name", response.getRestaurantName());

        // 假设餐厅开放时间是 17:00 到 23:00，间隔 60 分钟，应有 6 个时间段 (17, 18, 19, 20, 21, 22)
        assertEquals(6, response.getAvailableSlots().size());

        // 验证 19:00 的可用性: 总共 3 桌，预订了 1 桌，可用 2 桌
        var slot1900 = response.getAvailableSlots().stream()
                .filter(s -> s.getTime().equals(LocalTime.of(19, 0)))
                .findFirst()
                .orElseThrow(() -> new AssertionError("19:00 slot not found"));

        assertEquals(2, slot1900.getAvailableTables(), "At 19:00, 2 tables should be available.");
        assertEquals(3, slot1900.getTotalTables(), "Total tables should be 3.");
    }

    // =========================================================================
    // Test Case 10: 成功：完成预订 (Complete Happy Path)
    // =========================================================================
    @Test
    void shouldCompleteReservationSuccessfully() {
        // 1. Arrange
        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(2L);
        pendingReservation.setStatus(ReservationStatus.PENDING);
        pendingReservation.setReservationDate(pastDate);
        pendingReservation.setCustomer(mockCustomer);
        pendingReservation.setTable(mockTable);

        // 2. Mocking
        when(reservationRepository.findById(2L)).thenReturn(Optional.of(pendingReservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(pendingReservation);

        // 3. Act
        ReservationResponse response = reservationService.completeReservation(2L);

        // 4. Assert
        assertEquals(ReservationStatus.COMPLETED, pendingReservation.getStatus());
        // ⭐️ 最终修正：删除 .name()，直接比较 Enum 类型
        assertEquals(ReservationStatus.COMPLETED, response.getStatus());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    // =========================================================================
    // Test Case 11: 失败：完成已取消的预订 (Complete Conflict)
    // =========================================================================
    @Test
    void shouldThrowConflictExceptionWhenCompletingCancelledReservation() {
        // 1. Arrange
        Reservation cancelledReservation = new Reservation();
        cancelledReservation.setId(1L);
        cancelledReservation.setStatus(ReservationStatus.CANCELLED);
        cancelledReservation.setReservationDate(pastDate);
        cancelledReservation.setCustomer(mockCustomer);
        cancelledReservation.setTable(mockTable);

        // 2. Mocking
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(cancelledReservation));

        // 3. Act & Assert
        assertThrows(ResourceConflictException.class, () -> {
            reservationService.completeReservation(1L);
        });
        // 确保 save 方法没有被调用
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    // =========================================================================
    // Test Case 12: 失败：完成未来的预订 (Complete Validation)
    // =========================================================================
    @Test
    void shouldThrowValidationExceptionWhenCompletingFutureReservation() {
        // 1. Arrange
        Reservation futureReservation = new Reservation();
        futureReservation.setId(3L);
        futureReservation.setStatus(ReservationStatus.PENDING);
        futureReservation.setReservationDate(futureDate);
        futureReservation.setCustomer(mockCustomer);
        futureReservation.setTable(mockTable);

        // 2. Mocking
        when(reservationRepository.findById(3L)).thenReturn(Optional.of(futureReservation));

        // 3. Act & Assert
        assertThrows(ValidationException.class, () -> {
            reservationService.completeReservation(3L);
        });
        // 确保 save 方法没有被调用
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}