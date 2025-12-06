package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RestaurantService.
 */
@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant testRestaurant;
    private RestaurantTable testTable;

    @BeforeEach
    void setUp() {
        testRestaurant = new Restaurant();
        testRestaurant.setId(1L);
        testRestaurant.setName("Test Restaurant");
        testRestaurant.setAddress("123 Test Street");
        testRestaurant.setPhone("1234567890");
        testRestaurant.setOpeningTime(LocalTime.of(10, 0));
        testRestaurant.setClosingTime(LocalTime.of(22, 0));

        testTable = new RestaurantTable();
        testTable.setId(1L);
        testTable.setTableNumber("T01");
        testTable.setCapacity(4);
        testTable.setRestaurant(testRestaurant);
    }

    @Test
    @DisplayName("Should get all restaurants")
    void shouldGetAllRestaurants() {
        // Given
        when(restaurantRepository.findAll()).thenReturn(Arrays.asList(testRestaurant));

        // When
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();

        // Then
        assertNotNull(restaurants);
        assertEquals(1, restaurants.size());
        assertEquals("Test Restaurant", restaurants.get(0).getName());
    }

    @Test
    @DisplayName("Should create restaurant successfully")
    void shouldCreateRestaurantSuccessfully() {
        // Given
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("New Restaurant");
        request.setAddress("456 New Street");
        request.setPhone("9876543210");
        request.setOpeningTime(LocalTime.of(11, 0));
        request.setClosingTime(LocalTime.of(23, 0));

        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(testRestaurant);

        // When
        RestaurantResponse response = restaurantService.createRestaurant(request);

        // Then
        assertNotNull(response);
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    @DisplayName("Should throw exception when restaurant not found")
    void shouldThrowExceptionWhenRestaurantNotFound() {
        // Given
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> restaurantService.getRestaurantById(999L));

        assertTrue(exception.getMessage().contains("Restaurant"));
    }

    @Test
    @DisplayName("Should add table to restaurant successfully")
    void shouldAddTableToRestaurantSuccessfully() {
        // Given
        CreateTableRequest request = new CreateTableRequest();
        request.setTableNumber("T02");
        request.setCapacity(6);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(tableRepository.existsByRestaurantIdAndTableNumber(1L, "T02")).thenReturn(false);
        when(tableRepository.save(any(RestaurantTable.class))).thenReturn(testTable);

        // When
        TableResponse response = restaurantService.addTableToRestaurant(1L, request);

        // Then
        assertNotNull(response);
        verify(tableRepository).save(any(RestaurantTable.class));
    }

    @Test
    @DisplayName("Should throw exception when table number already exists")
    void shouldThrowExceptionWhenTableNumberExists() {
        // Given
        CreateTableRequest request = new CreateTableRequest();
        request.setTableNumber("T01");
        request.setCapacity(4);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(tableRepository.existsByRestaurantIdAndTableNumber(1L, "T01")).thenReturn(true);

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class,
                () -> restaurantService.addTableToRestaurant(1L, request));

        assertTrue(exception.getMessage().contains("already exists"));
        verify(tableRepository, never()).save(any());
    }
}
