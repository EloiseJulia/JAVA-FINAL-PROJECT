package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.repository.DiningTableRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@SuppressWarnings("nullness")
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private DiningTableRepository diningTableRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Main St");
        restaurant.setPhone("1234567890");
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
    }

    @Test
    void shouldCreateRestaurantSuccessfully() {
        // Given
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("New Restaurant");
        request.setAddress("456 Oak Ave");
        request.setPhone("9876543210");
        request.setOpeningTime(LocalTime.of(11, 0));
        request.setClosingTime(LocalTime.of(23, 0));

        List<CreateRestaurantRequest.TableDefinition> tables = new ArrayList<>();
        CreateRestaurantRequest.TableDefinition tableDef = new CreateRestaurantRequest.TableDefinition();
        tableDef.setTableNumber(1);
        tableDef.setCapacity(4);
        tables.add(tableDef);
        request.setTables(tables);

        Restaurant savedRestaurant = new Restaurant();
        savedRestaurant.setId(1L);
        savedRestaurant.setName(request.getName());

        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(savedRestaurant);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(savedRestaurant));
        when(diningTableRepository.findByRestaurantId(1L)).thenReturn(new ArrayList<>());

        // When
        RestaurantResponse response = restaurantService.create(request);

        // Then
        assertNotNull(response);
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
        verify(restaurantRepository, times(1)).findById(1L);
        verify(diningTableRepository).save(any(DiningTable.class));
    }

    @Test
    void shouldRejectDuplicateTableNumbers() {
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("Dup Tables");
        request.setAddress("X");
        request.setPhone("000");
        request.setOpeningTime(LocalTime.of(12, 0));
        request.setClosingTime(LocalTime.of(22, 0));
        List<CreateRestaurantRequest.TableDefinition> tables = new ArrayList<>();
        CreateRestaurantRequest.TableDefinition t1 = new CreateRestaurantRequest.TableDefinition();
        t1.setTableNumber(1);
        t1.setCapacity(2);
        CreateRestaurantRequest.TableDefinition t2 = new CreateRestaurantRequest.TableDefinition();
        t2.setTableNumber(1);
        t2.setCapacity(4);
        tables.add(t1);
        tables.add(t2);
        request.setTables(tables);
        assertThrows(com.restaurant.reservationapi.exception.ValidationException.class,
                () -> restaurantService.create(request));
    }

    @Test
    void shouldGetAllRestaurants() {
        // Given
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));
        when(diningTableRepository.findByRestaurantId(restaurant.getId())).thenReturn(new ArrayList<>());

        // When
        List<RestaurantResponse> responses = restaurantService.getAll();

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Test Restaurant", responses.get(0).getName());
    }

    @Test
    void shouldGetRestaurantById() {
        // Given
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findByRestaurantId(1L)).thenReturn(new ArrayList<>());

        // When
        RestaurantResponse response = restaurantService.getById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Restaurant", response.getName());
    }

    @Test
    void shouldThrowExceptionWhenRestaurantNotFound() {
        // Given
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.getById(999L);
        });
    }

    @Test
    void shouldCheckAvailabilitySuccessfully() {
        // Given
        DiningTable table1 = new DiningTable();
        table1.setId(1L);
        table1.setTableNumber(1);
        table1.setCapacity(4);

        DiningTable table2 = new DiningTable();
        table2.setId(2L);
        table2.setTableNumber(2);
        table2.setCapacity(2);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findByRestaurantId(1L)).thenReturn(List.of(table1, table2));
        when(reservationRepository.findConflicts(any(), any(), any(), any())).thenReturn(new ArrayList<>());

        LocalDate futureDate = LocalDate.now().plusDays(1);

        // When
        AvailabilityResponse response = restaurantService.checkAvailability(1L, futureDate);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getRestaurantId());
        assertEquals("Test Restaurant", response.getRestaurantName());
        assertEquals(futureDate.toString(), response.getDate());
        assertFalse(response.getAvailableSlots().isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenCheckingAvailabilityForNonExistentRestaurant() {
        // Given
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());
        LocalDate futureDate = LocalDate.now().plusDays(1);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            restaurantService.checkAvailability(999L, futureDate);
        });
    }
}
