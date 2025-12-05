package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.entity.*;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ConflictException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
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

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private DiningTableRepository tableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer mockCustomer;
    private DiningTable mockTable;
    private Restaurant mockRestaurant;

    @BeforeEach
    void setUp() {

        mockRestaurant = new Restaurant();
        mockRestaurant.setId(1L);
        mockRestaurant.setOpeningTime(LocalTime.of(10, 0));
        mockRestaurant.setClosingTime(LocalTime.of(22, 0));

        mockTable = new DiningTable();
        mockTable.setId(1L);
        mockTable.setCapacity(4);
        mockTable.setRestaurant(mockRestaurant);

        mockCustomer = new Customer();
        mockCustomer.setId(1L);
    }

    @Test
    void createReservation_Success() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, futureTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));

        when(reservationRepository.findConflictingReservations(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArguments()[0]);

        ReservationResponse response = reservationService.createReservation(request);

        assertNotNull(response);
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_Conflict_DoubleBooking() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, futureTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));

        when(reservationRepository.findConflictingReservations(any(), any(), any()))
                .thenReturn(List.of(new Reservation()));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void createReservation_CapacityExceeded() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0);

        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, futureTime, 5);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));

        assertThrows(BadRequestException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_PastTime() {

        LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, pastTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));

        assertThrows(BadRequestException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void cancelReservation_AlreadyCompleted_Fail() {
        Reservation completedReservation = new Reservation();
        completedReservation.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(completedReservation));

        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(1L));
    }
}