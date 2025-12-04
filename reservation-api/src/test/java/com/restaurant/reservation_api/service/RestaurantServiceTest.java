package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test St");
        restaurant.setPhone("1234567890");
        restaurant.setOpeningTime(LocalTime.of(11, 30));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        RestaurantTable table1 = new RestaurantTable();
        table1.setId(1L);
        table1.setTableNumber(1);
        table1.setCapacity(4);
        table1.setRestaurant(restaurant);

        RestaurantTable table2 = new RestaurantTable();
        table2.setId(2L);
        table2.setTableNumber(2);
        table2.setCapacity(6);
        table2.setRestaurant(restaurant);

        restaurant.setTables(Arrays.asList(table1, table2));
    }

    @Test
    void getAllRestaurants_Success() {
        // Arrange
        when(restaurantRepository.findAll()).thenReturn(Collections.singletonList(restaurant));

        // Act
        List<RestaurantResponse> result = restaurantService.getAllRestaurants();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Restaurant", result.get(0).name());
    }

    @Test
    void getRestaurantById_Success() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        // Act
        RestaurantResponse result = restaurantService.getRestaurantById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Restaurant", result.name());
        assertEquals(2, result.tables().size());
    }

    @Test
    void getRestaurantById_NotFound() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> restaurantService.getRestaurantById(1L));
    }

    @Test
    void getTablesByRestaurant_Success() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        // Act
        List<TableResponse> result = restaurantService.getTablesByRestaurant(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).tableNumber());
        assertEquals(4, result.get(0).capacity());
    }

    @Test
    void getAvailableTimeSlots_Success() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        // Act
        List<LocalTime> result = restaurantService.getAvailableTimeSlots(1L, java.time.LocalDate.now());

        // Assert
        assertNotNull(result);
        // 11:30-22:00，每2小时一个时间段
        // 可能的时间段：11:30, 13:30, 15:30, 17:30, 19:30
        assertTrue(result.contains(LocalTime.of(11, 30)));
        assertTrue(result.contains(LocalTime.of(19, 30)));
    }
}
