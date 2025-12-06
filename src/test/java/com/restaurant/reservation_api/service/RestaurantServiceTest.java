package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    @Mock
    private RestaurantTableRepository tableRepository;
    
    @Mock
    private ReservationRepository reservationRepository;
    
    @InjectMocks
    private RestaurantService restaurantService;
    
    private Restaurant restaurant;
    
    @BeforeEach
    void setUp() {
        restaurant = new Restaurant("Test Restaurant", "123 Main St", "555-0100",
                                    LocalTime.of(10, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);
        
        RestaurantTable table1 = new RestaurantTable("T1", 4, restaurant);
        table1.setId(1L);
        RestaurantTable table2 = new RestaurantTable("T2", 6, restaurant);
        table2.setId(2L);
        
        restaurant.setTables(List.of(table1, table2));
    }
    
    @Test
    void testGetAllRestaurants_Success() {
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));
        
        var result = restaurantService.getAllRestaurants();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Restaurant", result.get(0).name());
        verify(restaurantRepository, times(1)).findAll();
    }
    
    @Test
    void testGetRestaurantById_Success() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        var result = restaurantService.getRestaurantById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Restaurant", result.name());
        assertEquals(2, result.tables().size());
    }
    
    @Test
    void testGetRestaurantById_NotFound() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.getRestaurantById(1L);
        });
    }
    
    @Test
    void testCheckAvailability_Success() {
        LocalDate date = LocalDate.now().plusDays(1);
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findByRestaurantId(1L))
            .thenReturn(restaurant.getTables());
        when(reservationRepository.findConflictingReservations(any(), any(), any()))
            .thenReturn(List.of());
        
        var result = restaurantService.checkAvailability(1L, date);
        
        assertNotNull(result);
        assertEquals(1L, result.restaurantId());
        assertFalse(result.availableTimeSlots().isEmpty());
    }
    
    @Test
    void testCheckAvailability_RestaurantNotFound() {
        LocalDate date = LocalDate.now().plusDays(1);
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.checkAvailability(1L, date);
        });
    }
}

