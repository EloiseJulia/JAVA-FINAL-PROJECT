package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.response.AvailabilityResponse;
import com.resturant.reservation_api.exception.InvalidReservationTimeException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.repository.ReservationRepository;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private AvailabilityService availabilityService;

    private Restaurant restaurant;
    private Table table;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpenTime(LocalTime.of(9, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new Table();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setStatus(TableStatus.AVAILABLE);
        table.setRestaurant(restaurant);
    }

    @Test
    void getAvailability_RestaurantExists_ReturnsAvailabilityResponse() {
        // Given
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));
        when(tableRepository.findByRestaurantId(anyLong())).thenReturn(Arrays.asList(table));

        // When
        AvailabilityResponse response = availabilityService.getAvailability(1L, LocalDate.now());

        // Then
        assertNotNull(response);
        assertEquals(restaurant.getId(), response.getRestaurantId());
        assertEquals(restaurant.getName(), response.getRestaurantName());

        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findByRestaurantId(1L);
    }

    @Test
    void getAvailability_RestaurantNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            availabilityService.getAvailability(1L, LocalDate.now());
        });

        assertTrue(exception.getMessage().contains("Restaurant"));
        verify(restaurantRepository).findById(1L);
    }

    @Test
    void isTableAvailable_TableExistsAndAvailable_ReturnsTrue() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusDays(1);
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        // Mock the isWithinOperatingHours method to return true
        AvailabilityService spyService = spy(availabilityService);
        doReturn(true).when(spyService).isWithinOperatingHours(any(LocalDateTime.class), any(Restaurant.class));

        // When
        boolean result = spyService.isTableAvailable(1L, reservationTime, 2);

        // Then
        assertTrue(result);
        verify(tableRepository).findById(1L);
        verify(reservationRepository).findConflictingReservations(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void isTableAvailable_TableNotFound_ThrowsResourceNotFoundException() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusDays(1);
        when(tableRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            availabilityService.isTableAvailable(1L, reservationTime, 2);
        });

        assertTrue(exception.getMessage().contains("Table"));
        verify(tableRepository).findById(1L);
    }

    @Test
    void isTableAvailable_TableExceedsCapacity_ReturnsFalse() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusDays(1);
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));

        // When
        boolean result = availabilityService.isTableAvailable(1L, reservationTime, 10); // More than table capacity

        // Then
        assertFalse(result);
        verify(tableRepository).findById(1L);
    }

    @Test
    void findBestAvailableTable_TableAvailable_ReturnsTable() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusDays(1);
        when(tableRepository.findByRestaurantId(anyLong())).thenReturn(Arrays.asList(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        // When
        Table result = availabilityService.findBestAvailableTable(1L, reservationTime, 2);

        // Then
        assertNotNull(result);
        assertEquals(table.getId(), result.getId());
        verify(tableRepository).findByRestaurantId(1L);
        verify(reservationRepository).findConflictingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void findBestAvailableTable_NoTablesAvailable_ReturnsNull() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusDays(1);
        when(tableRepository.findByRestaurantId(anyLong())).thenReturn(Arrays.asList(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(new Reservation())); // Has conflicts

        // When
        Table result = availabilityService.findBestAvailableTable(1L, reservationTime, 2);

        // Then
        assertNull(result);
        verify(tableRepository).findByRestaurantId(1L);
        verify(reservationRepository).findConflictingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void validateReservationTime_TooSoon_ThrowsInvalidReservationTimeException() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusMinutes(30); // Less than 1 hour

        // When & Then
        InvalidReservationTimeException exception = assertThrows(InvalidReservationTimeException.class, () -> {
            availabilityService.validateReservationTime(reservationTime);
        });

        assertTrue(exception.getMessage().contains("Must book at least 1 hour in advance"));
    }

    @Test
    void validateReservationTime_TooFar_ThrowsInvalidReservationTimeException() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().plusDays(31); // More than 30 days

        // When & Then
        InvalidReservationTimeException exception = assertThrows(InvalidReservationTimeException.class, () -> {
            availabilityService.validateReservationTime(reservationTime);
        });

        assertTrue(exception.getMessage().contains("Cannot book more than 30 days in advance"));
    }

    @Test
    void isWithinOperatingHours_WithinHours_ReturnsTrue() {
        // Given
        LocalDateTime reservationTime = LocalDateTime.now().withHour(12).withMinute(0);
        Restaurant testRestaurant = new Restaurant();
        testRestaurant.setCloseTime(LocalTime.of(22, 0));
        testRestaurant.setOpenTime(LocalTime.of(9, 0));

        // When
        boolean result = availabilityService.isWithinOperatingHours(reservationTime, testRestaurant);

        // Then
        assertTrue(result);
    }

    @Test
    void isWithinOperatingHours_OutsideHours_ReturnsFalse() {
        // Given
        // 21:00 + 2 hours = 23:00, which is after closing time 22:00
        LocalDateTime reservationTime = LocalDateTime.now().withHour(21).withMinute(0);
        Restaurant testRestaurant = new Restaurant();
        testRestaurant.setCloseTime(LocalTime.of(22, 0));
        testRestaurant.setOpenTime(LocalTime.of(9, 0));

        // When
        boolean result = availabilityService.isWithinOperatingHours(reservationTime, testRestaurant);

        // Then
        assertFalse(result);
    }
}