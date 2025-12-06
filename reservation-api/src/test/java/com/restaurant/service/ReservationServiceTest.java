package com.restaurant.service;

import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks
    private ReservationService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindByIdSuccess() {
        Reservation r = new Reservation();
        r.setId(1L);

        when(reservationRepository.findById(1L))
            .thenReturn(Optional.of(r));

        Reservation found = service.findById(1L);
        assertEquals(1L, found.getId());
    }

    @Test
    void testFindByIdNotFound() {
        when(reservationRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.findById(1L));
    }

    @Test
    void testCancelReservation() {
        Reservation r = new Reservation();
        r.setId(1L);
        r.setStatus(ReservationStatus.ACTIVE);

        when(reservationRepository.findById(1L))
            .thenReturn(Optional.of(r));

        service.cancel(1L);

        assertEquals(ReservationStatus.CANCELLED, r.getStatus());
        verify(reservationRepository, times(1)).save(r);
    }
}
