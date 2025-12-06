package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.AvailabilityDTO;
import com.restaurant.reservation_api.dto.RestaurantDTO;
import com.restaurant.reservation_api.dto.TableDTO;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;
    private TableEntity table1;
    private TableEntity table2;
    private Reservation reservation;
    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        testDate = LocalDate.of(2024, 1, 15);

        table1 = new TableEntity();
        table1.setId(1L);
        table1.setTableNumber("A1");
        table1.setCapacity(4);
        
        table2 = new TableEntity();
        table2.setId(2L);
        table2.setTableNumber("B2");
        table2.setCapacity(6);

        reservation = new Reservation();
        reservation.setId(1L);

        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test Street");
        restaurant.setOpeningTime(LocalTime.of(11, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        restaurant.setTables(Arrays.asList(table1, table2));

        table1.setRestaurant(restaurant);
        table2.setRestaurant(restaurant);
    }

    @Test
    void getAllRestaurants_ShouldReturnListOfRestaurantDTOs() {
        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(2L);
        restaurant2.setName("Second Restaurant");
        restaurant2.setAddress("456 Another Street");
        restaurant2.setOpeningTime(LocalTime.of(10, 0));
        restaurant2.setClosingTime(LocalTime.of(21, 0));
        restaurant2.setTables(List.of());
        
        List<Restaurant> restaurants = Arrays.asList(restaurant, restaurant2);
        when(restaurantRepository.findAll()).thenReturn(restaurants);

        List<RestaurantDTO> result = restaurantService.getAllRestaurants();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("Test Restaurant");
        assertThat(result.get(0).getAddress()).isEqualTo("123 Test Street");
        assertThat(result.get(0).getTables()).hasSize(2);
        
        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(1).getName()).isEqualTo("Second Restaurant");
        assertThat(result.get(1).getTables()).isEmpty();
        
        verify(restaurantRepository).findAll();
    }

    @Test
    void getAllRestaurants_WhenNoRestaurantsExist_ShouldReturnEmptyList() {
        when(restaurantRepository.findAll()).thenReturn(List.of());

        List<RestaurantDTO> result = restaurantService.getAllRestaurants();

        assertThat(result).isEmpty();
        verify(restaurantRepository).findAll();
    }

    @Test
    void getRestaurantById_WhenRestaurantExists_ShouldReturnRestaurantDTO() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        RestaurantDTO result = restaurantService.getRestaurantById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Restaurant");
        assertThat(result.getAddress()).isEqualTo("123 Test Street");
        assertThat(result.getOpeningTime()).isEqualTo(LocalTime.of(11, 0));
        assertThat(result.getClosingTime()).isEqualTo(LocalTime.of(22, 0));
        assertThat(result.getTables()).hasSize(2);
        verify(restaurantRepository).findById(1L);
    }

    @Test
    void getRestaurantById_WhenRestaurantNotFound_ShouldThrowResourceNotFoundException() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.getRestaurantById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Restaurant not found");
        
        verify(restaurantRepository).findById(99L);
    }

    @Test
    void getAvailability_WhenRestaurantExistsAndTablesAvailable_ShouldReturnAvailabilityDTO() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationService.findOverlappingReservations(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());
        when(reservationService.findOverlappingReservations(eq(2L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        AvailabilityDTO result = restaurantService.getAvailability(1L, testDate);

        assertThat(result).isNotNull();
        assertThat(result.getAvailableTables()).hasSize(2);
        assertThat(result.getAvailableTables().get(0).getId()).isEqualTo(1L);
        assertThat(result.getAvailableTables().get(0).getTableNumber()).isEqualTo("A1");
        assertThat(result.getAvailableTables().get(0).getCapacity()).isEqualTo(4);
        
        verify(restaurantRepository).findById(1L);
        verify(reservationService, times(2)).findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAvailability_WhenRestaurantExistsAndSomeTablesBooked_ShouldReturnOnlyAvailableTables() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationService.findOverlappingReservations(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());
        when(reservationService.findOverlappingReservations(eq(2L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(reservation));

        AvailabilityDTO result = restaurantService.getAvailability(1L, testDate);

        assertThat(result).isNotNull();
        assertThat(result.getAvailableTables()).hasSize(1);
        assertThat(result.getAvailableTables().get(0).getId()).isEqualTo(1L);
        assertThat(result.getAvailableTables().get(0).getTableNumber()).isEqualTo("A1");
        
        verify(restaurantRepository).findById(1L);
        verify(reservationService, times(2)).findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAvailability_WhenRestaurantExistsAndAllTablesBooked_ShouldReturnEmptyList() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationService.findOverlappingReservations(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(reservation));
        when(reservationService.findOverlappingReservations(eq(2L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(reservation));

        AvailabilityDTO result = restaurantService.getAvailability(1L, testDate);

        assertThat(result).isNotNull();
        assertThat(result.getAvailableTables()).isEmpty();
        
        verify(restaurantRepository).findById(1L);
        verify(reservationService, times(2)).findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAvailability_WhenRestaurantNotFound_ShouldThrowResourceNotFoundException() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.getAvailability(99L, testDate))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Restaurant not found");
        
        verify(restaurantRepository).findById(99L);
        verify(reservationService, never()).findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAvailability_WhenRestaurantHasNoTables_ShouldReturnEmptyAvailability() {
        Restaurant emptyRestaurant = new Restaurant();
        emptyRestaurant.setId(3L);
        emptyRestaurant.setName("Empty Restaurant");
        emptyRestaurant.setTables(List.of());
        
        when(restaurantRepository.findById(3L)).thenReturn(Optional.of(emptyRestaurant));

        AvailabilityDTO result = restaurantService.getAvailability(3L, testDate);

        assertThat(result).isNotNull();
        assertThat(result.getAvailableTables()).isEmpty();
        
        verify(restaurantRepository).findById(3L);
        verify(reservationService, never()).findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAvailability_WithDifferentDates_ShouldUseCorrectDateRange() {
        LocalDate specificDate = LocalDate.of(2024, 12, 25);
        LocalDateTime expectedStart = LocalDateTime.of(2024, 12, 25, 0, 0);
        LocalDateTime expectedEnd = LocalDateTime.of(2024, 12, 26, 0, 0);
        
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationService.findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        restaurantService.getAvailability(1L, specificDate);

        verify(reservationService, atLeastOnce()).findOverlappingReservations(
                anyLong(),
                argThat(start -> start.equals(expectedStart)),
                argThat(end -> end.equals(expectedEnd))
        );
    }

    @Test
    void mapToDTO_ShouldCorrectlyMapRestaurantToDTO() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        RestaurantDTO result = restaurantService.getRestaurantById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Restaurant");
        assertThat(result.getAddress()).isEqualTo("123 Test Street");
        assertThat(result.getTables()).hasSize(2);
        assertThat(result.getTables().get(0).getTableNumber()).isEqualTo("A1");
        assertThat(result.getTables().get(1).getTableNumber()).isEqualTo("B2");
    }

    @Test
    void mapTableToDTO_ShouldCorrectlyMapTableToDTO() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        RestaurantDTO result = restaurantService.getRestaurantById(1L);

        assertThat(result.getTables()).isNotEmpty();
        TableDTO tableDTO = result.getTables().get(0);
        assertThat(tableDTO.getId()).isEqualTo(1L);
        assertThat(tableDTO.getTableNumber()).isEqualTo("A1");
        assertThat(tableDTO.getCapacity()).isEqualTo(4);
    }

    @Test
    void isTableAvailableForDay_WhenTableHasNoReservations_ShouldReturnTrue() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationService.findOverlappingReservations(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        AvailabilityDTO result = restaurantService.getAvailability(1L, testDate);

        assertThat(result.getAvailableTables()).hasSize(2);
    }

    @Test
    void isTableAvailableForDay_WhenTableHasReservations_ShouldReturnFalse() {
        Restaurant singleTableRestaurant = new Restaurant();
        singleTableRestaurant.setId(4L);
        singleTableRestaurant.setName("Single Table Restaurant");
        
        TableEntity singleTable = new TableEntity();
        singleTable.setId(10L);
        singleTable.setTableNumber("C3");
        singleTable.setCapacity(2);
        singleTable.setRestaurant(singleTableRestaurant);
        
        singleTableRestaurant.setTables(List.of(singleTable));
        
        when(restaurantRepository.findById(4L)).thenReturn(Optional.of(singleTableRestaurant));
        when(reservationService.findOverlappingReservations(eq(10L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(reservation));

        AvailabilityDTO result = restaurantService.getAvailability(4L, testDate);

        assertThat(result.getAvailableTables()).isEmpty();
    }

    @Test
    void getAllRestaurants_ShouldCallRepositoryExactlyOnce() {
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));

        restaurantService.getAllRestaurants();

        verify(restaurantRepository, times(1)).findAll();
        verifyNoMoreInteractions(restaurantRepository);
    }

    @Test
    void getRestaurantById_ShouldCallRepositoryExactlyOnce() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        restaurantService.getRestaurantById(1L);

        verify(restaurantRepository, times(1)).findById(1L);
        verifyNoMoreInteractions(restaurantRepository);
    }

    @Test
    void getRestaurantById_WhenTableHasNullValues_ShouldHandleGracefully() {
        TableEntity nullTable = new TableEntity();
        nullTable.setId(3L);
        
        Restaurant restaurantWithNullTable = new Restaurant();
        restaurantWithNullTable.setId(5L);
        restaurantWithNullTable.setName("Null Table Restaurant");
        restaurantWithNullTable.setTables(Arrays.asList(nullTable));
        
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(restaurantWithNullTable));

        RestaurantDTO result = restaurantService.getRestaurantById(5L);

        assertThat(result).isNotNull();
        assertThat(result.getTables()).hasSize(1);
        assertThat(result.getTables().get(0).getId()).isEqualTo(3L);
    }

    @Test
    void getRestaurantById_WhenRestaurantHasNullOpeningHours_ShouldHandleGracefully() {
        Restaurant restaurantWithoutHours = new Restaurant();
        restaurantWithoutHours.setId(6L);
        restaurantWithoutHours.setName("24/7 Restaurant");
        restaurantWithoutHours.setTables(List.of());
        
        when(restaurantRepository.findById(6L)).thenReturn(Optional.of(restaurantWithoutHours));

        RestaurantDTO result = restaurantService.getRestaurantById(6L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(6L);
        assertThat(result.getName()).isEqualTo("24/7 Restaurant");
        assertThat(result.getOpeningTime()).isNull();
        assertThat(result.getClosingTime()).isNull();
    }
}