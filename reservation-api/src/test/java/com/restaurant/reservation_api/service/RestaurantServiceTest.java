package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.util.ResponseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    @Mock
    private RestaurantTableRepository tableRepository;
    
    @Mock
    private ResponseMapper responseMapper;
    
    @InjectMocks
    private RestaurantService restaurantService;
    
    private Restaurant restaurant;
    private RestaurantResponse restaurantResponse;
    private CreateRestaurantRequest createRequest;
    
    @BeforeEach
    void setUp() {
        restaurant = new Restaurant("Test Restaurant", "123 Street", "+1234567890",
            LocalTime.of(11, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);
        
        restaurantResponse = RestaurantResponse.builder()
            .id(1L)
            .name("Test Restaurant")
            .address("123 Street")
            .phone("+1234567890")
            .openingTime(LocalTime.of(11, 0))
            .closingTime(LocalTime.of(22, 0))
            .totalTables(5)
            .isOpenNow(true)
            .build();
        
        createRequest = new CreateRestaurantRequest();
        createRequest.setName("Test Restaurant");
        createRequest.setAddress("123 Street");
        createRequest.setPhone("+1234567890");
        createRequest.setOpeningTime(LocalTime.of(11, 0));
        createRequest.setClosingTime(LocalTime.of(22, 0));
    }
    
    @Test
    void createRestaurant_ShouldCreateRestaurant_WhenOpeningHoursValid() {
        // Arrange
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);
        when(responseMapper.mapToRestaurantResponse(restaurant)).thenReturn(restaurantResponse);
        
        // Act
        RestaurantResponse result = restaurantService.createRestaurant(createRequest);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Restaurant");
        
        verify(restaurantRepository).save(any(Restaurant.class));
        verify(responseMapper).mapToRestaurantResponse(restaurant);
    }
    
    @Test
    void createRestaurant_ShouldThrowBadRequestException_WhenOpeningTimeAfterClosing() {
        // Arrange
        createRequest.setOpeningTime(LocalTime.of(22, 0));
        createRequest.setClosingTime(LocalTime.of(11, 0));
        
        // Act & Assert
        assertThatThrownBy(() -> restaurantService.createRestaurant(createRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Opening time must be before closing time");
        
        verify(restaurantRepository, never()).save(any());
        verify(responseMapper, never()).mapToRestaurantResponse(any());
    }
    
    @Test
    void createRestaurant_ShouldThrowBadRequestException_WhenOpeningHoursTooShort() {
        // Arrange
        createRequest.setOpeningTime(LocalTime.of(11, 0));
        createRequest.setClosingTime(LocalTime.of(11, 30)); // Only 30 minutes
        
        // Act & Assert
        assertThatThrownBy(() -> restaurantService.createRestaurant(createRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Restaurant must be open for at least 1 hours");
        
        verify(restaurantRepository, never()).save(any());
        verify(responseMapper, never()).mapToRestaurantResponse(any());
    }
    
    @Test
    void getRestaurantById_ShouldReturnRestaurant_WhenExists() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(responseMapper.mapToRestaurantResponse(restaurant)).thenReturn(restaurantResponse);
        
        // Act
        RestaurantResponse result = restaurantService.getRestaurantById(1L);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        
        verify(restaurantRepository).findById(1L);
        verify(responseMapper).mapToRestaurantResponse(restaurant);
    }
    
    @Test
    void getRestaurantById_ShouldThrowNotFoundException_WhenNotExists() {
        // Arrange
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> restaurantService.getRestaurantById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Restaurant not found");
        
        verify(restaurantRepository).findById(99L);
        verify(responseMapper, never()).mapToRestaurantResponse(any());
    }
    
    @Test
    void getAllRestaurants_ShouldReturnAllRestaurants() {
        // Arrange
        Restaurant restaurant2 = new Restaurant("Second Restaurant", "456 Avenue", "+0987654321",
            LocalTime.of(12, 0), LocalTime.of(23, 0));
        restaurant2.setId(2L);
        
        RestaurantResponse restaurantResponse2 = RestaurantResponse.builder()
            .id(2L)
            .name("Second Restaurant")
            .address("456 Avenue")
            .phone("+0987654321")
            .openingTime(LocalTime.of(12, 0))
            .closingTime(LocalTime.of(23, 0))
            .totalTables(3)
            .isOpenNow(false)
            .build();
        
        List<Restaurant> restaurants = Arrays.asList(restaurant, restaurant2);
        List<RestaurantResponse> expectedResponses = Arrays.asList(restaurantResponse, restaurantResponse2);
        
        when(restaurantRepository.findAll()).thenReturn(restaurants);
        when(responseMapper.mapToRestaurantResponse(restaurant)).thenReturn(restaurantResponse);
        when(responseMapper.mapToRestaurantResponse(restaurant2)).thenReturn(restaurantResponse2);
        
        // Act
        List<RestaurantResponse> result = restaurantService.getAllRestaurants();
        
        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(RestaurantResponse::getId)
            .containsExactly(1L, 2L);
        
        verify(restaurantRepository).findAll();
        verify(responseMapper, times(2)).mapToRestaurantResponse(any(Restaurant.class));
    }
    
    @Test
    void checkAvailability_ShouldReturnTrue_WhenRestaurantHasTables() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(
            Arrays.asList(
                new RestaurantTable(101, 2, restaurant),
                new RestaurantTable(102, 4, restaurant)
            )
        );
        
        // Act
        boolean result = restaurantService.checkAvailability(1L, java.time.LocalDate.now());
        
        // Assert
        assertThat(result).isTrue();
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findByRestaurantId(1L);
    }
    
    @Test
    void checkAvailability_ShouldReturnFalse_WhenRestaurantHasNoTables() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(Collections.emptyList());
        
        // Act
        boolean result = restaurantService.checkAvailability(1L, java.time.LocalDate.now());
        
        // Assert
        assertThat(result).isFalse();
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findByRestaurantId(1L);
    }
    
    @Test
    void checkAvailability_ShouldThrowNotFoundException_WhenRestaurantNotExists() {
        // Arrange
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> restaurantService.checkAvailability(99L, java.time.LocalDate.now()))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Restaurant not found");
        
        verify(restaurantRepository).findById(99L);
        verify(tableRepository, never()).findByRestaurantId(anyLong());
    }
    
    @Test
    void getRestaurantTables_ShouldReturnTables_WhenRestaurantExists() {
        // Arrange
        RestaurantTable table1 = new RestaurantTable(101, 2, restaurant);
        RestaurantTable table2 = new RestaurantTable(102, 4, restaurant);
        List<RestaurantTable> tables = Arrays.asList(table1, table2);
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(tables);
        
        // Act
        List<RestaurantTable> result = restaurantService.getRestaurantTables(1L);
        
        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(RestaurantTable::getTableNumber)
            .containsExactly(101, 102);
        
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findByRestaurantId(1L);
    }
    
    @Test
    void findTablesByCapacity_ShouldReturnTables_WhenAvailable() {
        // Arrange
        RestaurantTable table1 = new RestaurantTable(101, 2, restaurant);
        RestaurantTable table2 = new RestaurantTable(102, 4, restaurant);
        List<RestaurantTable> tables = Arrays.asList(table2); // Only table2 has capacity >= 4
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findAvailableTablesByRestaurantIdAndGuests(1L, 4))
            .thenReturn(tables);
        
        // Act
        List<RestaurantTable> result = restaurantService.findTablesByCapacity(1L, 4);
        
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTableNumber()).isEqualTo("T-102");
        
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findAvailableTablesByRestaurantIdAndGuests(1L, 4);
    }
}