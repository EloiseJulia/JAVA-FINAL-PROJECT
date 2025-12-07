package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequestDto;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TableEntityRepository tableEntityRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;
    private TableEntity table;

    @BeforeEach
    void setUp() {
        // 准备通用测试数据
        customer = new Customer();
        customer.setId(1L);
        customer.setName("Alice");
        customer.setEmail("alice@example.com");

        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Bistro Moderne");
        restaurant.setOpeningTime(LocalTime.of(11, 0)); // 11:00
        restaurant.setClosingTime(LocalTime.of(22, 0)); // 22:00

        table = new TableEntity();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);
    }

    // ===== 成功场景 =====

    @Test
    void shouldCreateReservationSuccessfully_WhenAllConditionsMet() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableEntityRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        // 👇 关键修复：mock save() 返回一个非 null 的 Reservation
        Reservation savedReservation = new Reservation();
        savedReservation.setId(100L);
        savedReservation.setCustomer(customer);
        savedReservation.setTableEntity(table);
        savedReservation.setGuests(3);
        savedReservation.setReservationTime(LocalDateTime.of(2025, 12, 15, 19, 0));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        ReservationRequestDto dto = new ReservationRequestDto();
        dto.setCustomerId(1L);
        dto.setTableId(1L);
        dto.setGuests(3);
        dto.setReservationTime(LocalDateTime.of(2025, 12, 15, 19, 0));

        // When
        var result = reservationService.createReservation(dto);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(1L, result.getCustomerId());
        assertEquals(1L, result.getTableId());
        assertEquals(3, result.getGuests());
        verify(reservationRepository).save(any(Reservation.class));
    }

    // ===== 错误场景 =====

    @Test
    void shouldThrowBusinessException_WhenReservationTimeIsInPast() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableEntityRepository.findById(1L)).thenReturn(Optional.of(table));

        ReservationRequestDto dto = new ReservationRequestDto();
        dto.setCustomerId(1L);
        dto.setTableId(1L);
        dto.setGuests(2);
        dto.setReservationTime(LocalDateTime.of(2020, 1, 1, 12, 0)); // Past!

        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(dto));
        assertTrue(exception.getMessage().contains("future"));
    }

    @Test
    void shouldThrowBusinessException_WhenGuestsExceedTableCapacity() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableEntityRepository.findById(1L)).thenReturn(Optional.of(table));

        ReservationRequestDto dto = new ReservationRequestDto();
        dto.setCustomerId(1L);
        dto.setTableId(1L);
        dto.setGuests(10); // > capacity=4
        dto.setReservationTime(LocalDateTime.of(2025, 12, 15, 19, 0));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(dto));
        assertTrue(exception.getMessage().contains("exceeds"));
    }

    @Test
    void shouldThrowBusinessException_WhenReservationTimeBeforeOpeningHours() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableEntityRepository.findById(1L)).thenReturn(Optional.of(table));

        ReservationRequestDto dto = new ReservationRequestDto();
        dto.setCustomerId(1L);
        dto.setTableId(1L);
        dto.setGuests(2);
        dto.setReservationTime(LocalDateTime.of(2025, 12, 15, 10, 0)); // 10:00 < 11:00

        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(dto));
        assertTrue(exception.getMessage().contains("between"));
    }

    @Test
    void shouldThrowBusinessException_WhenTableAlreadyReservedAtSameTime() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableEntityRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), any()))
                .thenReturn(Collections.singletonList(new Reservation()));

        ReservationRequestDto dto = new ReservationRequestDto();
        dto.setCustomerId(1L);
        dto.setTableId(1L);
        dto.setGuests(2);
        dto.setReservationTime(LocalDateTime.of(2025, 12, 15, 19, 0));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(dto));
        assertTrue(exception.getMessage().contains("already reserved"));
    }
}