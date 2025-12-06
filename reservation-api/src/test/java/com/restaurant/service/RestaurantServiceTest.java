package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;
    private RestaurantTable table1;
    private RestaurantTable table2;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant("Test Restaurant", "123 Test St", "123456789",
                LocalTime.of(10, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);

        table1 = new RestaurantTable(1, 2);
        table1.setId(1L);
        table1.setRestaurant(restaurant);

        table2 = new RestaurantTable(2, 4);
        table2.setId(2L);
        table2.setRestaurant(restaurant);

        restaurant.getTables().add(table1);
        restaurant.getTables().add(table2);
    }

    @Test
    void shouldReturnAllRestaurants() {
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));

        List<RestaurantResponse> responses = restaurantService.findAll();

        assertEquals(1, responses.size());
        assertEquals("Test Restaurant", responses.get(0).getName());
    }

    @Test
    void shouldReturnRestaurantById() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        RestaurantResponse response = restaurantService.findById(1L);

        assertNotNull(response);
        assertEquals("Test Restaurant", response.getName());
        assertEquals(2, response.getTables().size());
    }

    @Test
    void shouldThrowExceptionWhenRestaurantNotFound() {
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> restaurantService.findById(999L));

        assertTrue(exception.getMessage().contains("Restaurant not found"));
    }

    @Test
    void shouldReturnAvailabilityWithAllTablesWhenNoReservations() {
        LocalDate futureDate = LocalDate.now().plusDays(1);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByRestaurantAndDate(anyLong(), any(), anyList()))
                .thenReturn(Collections.emptyList());

        AvailabilityResponse response = restaurantService.getAvailability(1L, futureDate);

        assertNotNull(response);
        assertEquals(1L, response.getRestaurantId());
        assertFalse(response.getTimeSlots().isEmpty());
        assertEquals(2, response.getTimeSlots().get(0).getAvailableTables().size());
    }

    @Test
    void shouldExcludeBookedTablesFromAvailability() {
        LocalDate futureDate = LocalDate.now().plusDays(1);
        LocalTime bookedSlot = LocalTime.of(12, 0);

        Reservation existingReservation = new Reservation();
        existingReservation.setTable(table1);
        existingReservation.setTimeSlot(bookedSlot);
        existingReservation.setStatus(ReservationStatus.CONFIRMED);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByRestaurantAndDate(anyLong(), any(), anyList()))
                .thenReturn(List.of(existingReservation));

        AvailabilityResponse response = restaurantService.getAvailability(1L, futureDate);

        assertNotNull(response);
        AvailabilityResponse.TimeSlotAvailability slot12 = response.getTimeSlots().stream()
                .filter(s -> s.getTimeSlot().equals(bookedSlot))
                .findFirst()
                .orElse(null);

        if (slot12 != null) {
            assertEquals(1, slot12.getAvailableTables().size());
            assertEquals(2L, slot12.getAvailableTables().get(0).getId());
        }
    }

    @Test
    void shouldThrowExceptionWhenCheckingAvailabilityForPastDate() {
        LocalDate pastDate = LocalDate.now().minusDays(1);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> restaurantService.getAvailability(1L, pastDate));

        assertTrue(exception.getMessage().contains("past dates"));
    }
}
