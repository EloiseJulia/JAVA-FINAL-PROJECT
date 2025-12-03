package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TableServiceTest {

    @Mock
    private TableRepository tableRepository;

    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private TableService tableService;

    private Restaurant restaurant;
    private Table table;
    private CreateTableRequest createRequest;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");

        table = new Table();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        createRequest = new CreateTableRequest(2, 6);
    }

    @Test
    void createTable_success() {
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);
        when(tableRepository.save(any(Table.class))).thenAnswer(invocation -> {
            Table t = invocation.getArgument(0);
            t.setId(2L);
            return t;
        });

        TableResponse response = tableService.createTable(1L, createRequest);

        assertNotNull(response);
        assertEquals(2, response.tableNumber());
        assertEquals(6, response.capacity());
        assertEquals(1L, response.restaurantId());
        verify(restaurantService).getRestaurantEntity(1L);
        verify(tableRepository).save(any(Table.class));
    }

    @Test
    void getTablesByRestaurantId_success() {
        Table table2 = new Table();
        table2.setId(2L);
        table2.setTableNumber(2);
        table2.setCapacity(6);
        table2.setRestaurant(restaurant);

        when(tableRepository.findByRestaurantId(1L)).thenReturn(Arrays.asList(table, table2));

        List<TableResponse> responses = tableService.getTablesByRestaurantId(1L);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1, responses.get(0).tableNumber());
        assertEquals(2, responses.get(1).tableNumber());
        verify(tableRepository).findByRestaurantId(1L);
    }

    @Test
    void getTablesByRestaurantId_returnsEmptyList_whenNoTables() {
        when(tableRepository.findByRestaurantId(1L)).thenReturn(Arrays.asList());

        List<TableResponse> responses = tableService.getTablesByRestaurantId(1L);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(tableRepository).findByRestaurantId(1L);
    }

    @Test
    void findAvailableTablesForReservation_filtersByCapacity() {
        Table smallTable = new Table();
        smallTable.setId(2L);
        smallTable.setTableNumber(2);
        smallTable.setCapacity(2);
        smallTable.setRestaurant(restaurant);

        Table largeTable = new Table();
        largeTable.setId(3L);
        largeTable.setTableNumber(3);
        largeTable.setCapacity(8);
        largeTable.setRestaurant(restaurant);

        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(1L, 4))
                .thenReturn(Arrays.asList(table, largeTable));

        LocalDateTime reservationDateTime = LocalDateTime.of(2025, 12, 15, 14, 0);
        List<Table> availableTables = tableService.findAvailableTablesForReservation(1L, reservationDateTime, 4);

        assertNotNull(availableTables);
        assertEquals(2, availableTables.size());
        assertTrue(availableTables.contains(table));
        assertTrue(availableTables.contains(largeTable));
        assertFalse(availableTables.contains(smallTable));
        verify(tableRepository).findByRestaurantIdAndCapacityGreaterThanEqual(1L, 4);
    }

    @Test
    void findAvailableTablesForReservation_returnsEmpty_whenNoTablesMeetCapacity() {
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(1L, 10))
                .thenReturn(Arrays.asList());

        LocalDateTime reservationDateTime = LocalDateTime.of(2025, 12, 15, 14, 0);
        List<Table> availableTables = tableService.findAvailableTablesForReservation(1L, reservationDateTime, 10);

        assertNotNull(availableTables);
        assertTrue(availableTables.isEmpty());
        verify(tableRepository).findByRestaurantIdAndCapacityGreaterThanEqual(1L, 10);
    }

    @Test
    void findAvailableTablesForReservation_includesTablesWithExactCapacity() {
        Table exactCapacityTable = new Table();
        exactCapacityTable.setId(2L);
        exactCapacityTable.setCapacity(4);
        exactCapacityTable.setRestaurant(restaurant);

        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(1L, 4))
                .thenReturn(Arrays.asList(table, exactCapacityTable));

        LocalDateTime reservationDateTime = LocalDateTime.of(2025, 12, 15, 14, 0);
        List<Table> availableTables = tableService.findAvailableTablesForReservation(1L, reservationDateTime, 4);

        assertNotNull(availableTables);
        assertEquals(2, availableTables.size());
        assertTrue(availableTables.contains(exactCapacityTable));
    }

    @Test
    void getTableEntity_success() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        Table result = tableService.getTableEntity(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1, result.getTableNumber());
        assertEquals(4, result.getCapacity());
        verify(tableRepository).findById(1L);
    }

    @Test
    void getTableEntity_throwsException_whenNotFound() {
        when(tableRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> tableService.getTableEntity(999L));
        verify(tableRepository).findById(999L);
    }
}

