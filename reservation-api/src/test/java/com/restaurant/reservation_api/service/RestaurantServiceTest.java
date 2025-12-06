package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.repository.RestaurantRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;
    private CreateRestaurantRequest createRequest;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test Street");
        restaurant.setPhone("+1234567890");
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        createRequest = new CreateRestaurantRequest(
                "New Restaurant",
                "456 New Avenue",
                "+9876543210",
                LocalTime.of(10, 0),
                LocalTime.of(20, 0)
        );
    }

    @Test
    void createRestaurant_success() {
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(invocation -> {
            Restaurant r = invocation.getArgument(0);
            r.setId(2L);
            return r;
        });

        RestaurantResponse response = restaurantService.createRestaurant(createRequest);

        assertNotNull(response);
        assertEquals("New Restaurant", response.name());
        assertEquals("456 New Avenue", response.address());
        assertEquals("+9876543210", response.phone());
        assertEquals(LocalTime.of(10, 0), response.openingTime());
        assertEquals(LocalTime.of(20, 0), response.closingTime());
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    void createRestaurant_throwsException_whenInvalidOperatingHours() {
        CreateRestaurantRequest invalidRequest = new CreateRestaurantRequest(
                "Invalid Restaurant",
                "Address",
                "+1234567890",
                LocalTime.of(22, 0),
                LocalTime.of(12, 0)
        );

        assertThrows(ValidationException.class, () -> restaurantService.createRestaurant(invalidRequest));
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void createRestaurant_throwsException_whenClosingTimeEqualsOpeningTime() {
        CreateRestaurantRequest invalidRequest = new CreateRestaurantRequest(
                "Invalid Restaurant",
                "Address",
                "+1234567890",
                LocalTime.of(12, 0),
                LocalTime.of(12, 0)
        );

        assertThrows(ValidationException.class, () -> restaurantService.createRestaurant(invalidRequest));
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void getRestaurantById_success() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        RestaurantResponse response = restaurantService.getRestaurantById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Test Restaurant", response.name());
        assertEquals("123 Test Street", response.address());
        verify(restaurantRepository).findById(1L);
    }

    @Test
    void getRestaurantById_throwsException_whenNotFound() {
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> restaurantService.getRestaurantById(999L));
        verify(restaurantRepository).findById(999L);
    }

    @Test
    void getAllRestaurants_success() {
        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(2L);
        restaurant2.setName("Restaurant 2");

        when(restaurantRepository.findAll()).thenReturn(Arrays.asList(restaurant, restaurant2));

        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
        verify(restaurantRepository).findAll();
    }

    @Test
    void getAllRestaurants_returnsEmptyList_whenNoRestaurants() {
        when(restaurantRepository.findAll()).thenReturn(Arrays.asList());

        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void validateRestaurantExists_success() {
        when(restaurantRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> restaurantService.validateRestaurantExists(1L));
        verify(restaurantRepository).existsById(1L);
    }

    @Test
    void validateRestaurantExists_throwsException_whenNotFound() {
        when(restaurantRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> restaurantService.validateRestaurantExists(999L));
        verify(restaurantRepository).existsById(999L);
    }

    @Test
    void getRestaurantEntity_success() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        Restaurant result = restaurantService.getRestaurantEntity(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Restaurant", result.getName());
        verify(restaurantRepository).findById(1L);
    }

    @Test
    void getRestaurantEntity_throwsException_whenNotFound() {
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> restaurantService.getRestaurantEntity(999L));
        verify(restaurantRepository).findById(999L);
    }
}




