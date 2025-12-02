package com.restaurant.service;

import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    @Mock
    private TableRepository tableRepository;
    
    @Mock
    private ReservationRepository reservationRepository;
    
    @InjectMocks
    private RestaurantService restaurantService;
    
    private Restaurant testRestaurant;
    
    @BeforeEach
    void setUp() {
        testRestaurant = new Restaurant();
        testRestaurant.setId(1L);
        testRestaurant.setName("Test Restaurant");
        testRestaurant.setAddress("123 Main St");
        testRestaurant.setPhone("1234567890");
        testRestaurant.setOpeningTime(LocalTime.of(12, 0));
        testRestaurant.setClosingTime(LocalTime.of(22, 0));
    }
    
    @Test
    void shouldGetAllRestaurantsSuccessfully() {
        List<Restaurant> restaurants = List.of(testRestaurant);
        
        when(restaurantRepository.findAll()).thenReturn(restaurants);
        
        var result = restaurantService.getAllRestaurants();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Restaurant", result.get(0).name());
    }
    
    @Test
    void shouldGetRestaurantByIdSuccessfully() {
        Table table = new Table();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(testRestaurant);
        testRestaurant.setTables(List.of(table));
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        
        var result = restaurantService.getRestaurantById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Restaurant", result.name());
        assertEquals(1, result.tables().size());
    }
    
    @Test
    void shouldThrowExceptionWhenRestaurantNotFound() {
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.getRestaurantById(999L);
        });
    }
    
    @Test
    void shouldCheckAvailabilitySuccessfully() {
        Table table1 = new Table();
        table1.setId(1L);
        table1.setTableNumber(1);
        table1.setCapacity(4);
        table1.setRestaurant(testRestaurant);
        
        Table table2 = new Table();
        table2.setId(2L);
        table2.setTableNumber(2);
        table2.setCapacity(6);
        table2.setRestaurant(testRestaurant);
        
        List<Table> tables = List.of(table1, table2);
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(tables);
        when(reservationRepository.findByRestaurantIdAndDate(any(), any(), any()))
            .thenReturn(new ArrayList<>());
        
        LocalDate date = LocalDate.now().plusDays(1);
        var result = restaurantService.checkAvailability(1L, date);
        
        assertNotNull(result);
        assertEquals(1L, result.restaurantId());
        assertFalse(result.availableSlots().isEmpty());
        assertTrue(result.availableSlots().size() <= 10);
    }
}

