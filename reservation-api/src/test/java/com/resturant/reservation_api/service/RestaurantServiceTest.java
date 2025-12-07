package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateRestaurantRequest;
import com.resturant.reservation_api.dto.request.UpdateRestaurantRequest;
import com.resturant.reservation_api.dto.response.RestaurantResponse;
import com.resturant.reservation_api.dto.response.RestaurantSummary;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private TableRepository tableRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;
    private CreateRestaurantRequest createRequest;
    private UpdateRestaurantRequest updateRequest;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test St");
        restaurant.setPhone("+1-555-123-4567");
        restaurant.setDescription("A test restaurant");
        restaurant.setOpenTime(LocalTime.of(9, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        createRequest = new CreateRestaurantRequest();
        createRequest.setName("New Restaurant");
        createRequest.setAddress("456 New St");
        createRequest.setPhone("+1-555-987-6543");
        createRequest.setDescription("A new restaurant");
        createRequest.setOpenTime(LocalTime.of(10, 0));
        createRequest.setCloseTime(LocalTime.of(23, 0));

        updateRequest = new UpdateRestaurantRequest();
        updateRequest.setName("Updated Restaurant");
        updateRequest.setAddress("789 Updated St");
        updateRequest.setPhone("+1-555-111-2222");
        updateRequest.setDescription("An updated restaurant");
        updateRequest.setOpenTime(LocalTime.of(8, 0));
        updateRequest.setCloseTime(LocalTime.of(21, 0));
    }

    @Test
    void createRestaurant_Success() {
        // Given
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        // When
        RestaurantResponse response = restaurantService.createRestaurant(createRequest);

        // Then
        assertNotNull(response);
        assertEquals(restaurant.getId(), response.getId());
        assertEquals(restaurant.getName(), response.getName());
        assertEquals(restaurant.getAddress(), response.getAddress());

        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    void getRestaurantById_RestaurantExists_ReturnsRestaurantResponse() {
        // Given
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));

        // When
        RestaurantResponse response = restaurantService.getRestaurantById(1L);

        // Then
        assertNotNull(response);
        assertEquals(restaurant.getId(), response.getId());
        assertEquals(restaurant.getName(), response.getName());
        assertEquals(restaurant.getAddress(), response.getAddress());

        verify(restaurantRepository).findById(1L);
    }

    @Test
    void getRestaurantById_RestaurantNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.getRestaurantById(1L);
        });

        assertTrue(exception.getMessage().contains("Restaurant"));
        verify(restaurantRepository).findById(1L);
    }

    @Test
    void updateRestaurant_RestaurantExists_Success() {
        // Given
        Restaurant updatedRestaurant = new Restaurant();
        updatedRestaurant.setId(1L);
        updatedRestaurant.setName("Updated Restaurant");
        updatedRestaurant.setAddress("789 Updated St");
        updatedRestaurant.setPhone("+1-555-111-2222");
        updatedRestaurant.setDescription("An updated restaurant");
        updatedRestaurant.setOpenTime(LocalTime.of(8, 0));
        updatedRestaurant.setCloseTime(LocalTime.of(21, 0));

        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(updatedRestaurant);

        // When
        RestaurantResponse response = restaurantService.updateRestaurant(1L, updateRequest);

        // Then
        assertNotNull(response);
        assertEquals(updatedRestaurant.getId(), response.getId());
        assertEquals(updatedRestaurant.getName(), response.getName());
        assertEquals(updatedRestaurant.getAddress(), response.getAddress());

        verify(restaurantRepository).findById(1L);
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    void getAllRestaurants_ReturnsListOfRestaurantSummaries() {
        // Given
        RestaurantSummary summary = new RestaurantSummary(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                0, // capacity
                0  // availableTableCount
        );
        
        when(restaurantRepository.findAll()).thenReturn(Arrays.asList(restaurant));

        // When
        List<RestaurantSummary> response = restaurantService.getAllRestaurants();

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(summary.getId(), response.get(0).getId());
        assertEquals(summary.getName(), response.get(0).getName());

        verify(restaurantRepository).findAll();
    }

    @Test
    void searchRestaurants_ReturnsMatchingRestaurants() {
        // Given
        when(restaurantRepository.findByAddressContaining(anyString())).thenReturn(Arrays.asList(restaurant));

        // When
        List<RestaurantSummary> response = restaurantService.searchRestaurants("Test");

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(restaurant.getId(), response.get(0).getId());
        assertEquals(restaurant.getName(), response.get(0).getName());

        verify(restaurantRepository).findByAddressContaining("Test");
    }

    @Test
    void deleteRestaurant_RestaurantExists_DeletesSuccessfully() {
        // Given
        when(restaurantRepository.existsById(anyLong())).thenReturn(true);

        // When
        restaurantService.deleteRestaurant(1L);

        // Then
        verify(restaurantRepository).existsById(1L);
        verify(restaurantRepository).deleteById(1L);
    }

    @Test
    void deleteRestaurant_RestaurantNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(restaurantRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.deleteRestaurant(1L);
        });

        assertTrue(exception.getMessage().contains("Restaurant"));
        verify(restaurantRepository).existsById(1L);
        verify(restaurantRepository, never()).deleteById(anyLong());
    }
}