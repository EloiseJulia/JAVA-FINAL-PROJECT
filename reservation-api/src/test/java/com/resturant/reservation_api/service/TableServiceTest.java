package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateTableRequest;
import com.resturant.reservation_api.dto.response.TableResponse;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import com.resturant.reservation_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TableServiceTest {

    @Mock
    private TableRepository tableRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private TableService tableService;

    private Table table;
    private Restaurant restaurant;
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
        table.setStatus(TableStatus.AVAILABLE);
        table.setRestaurant(restaurant);

        createRequest = new CreateTableRequest();
        createRequest.setRestaurantId(1L);
        createRequest.setTableNumber(2);
        createRequest.setCapacity(6);
    }

    @Test
    void createTable_RestaurantExists_Success() {
        // Given
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));
        when(tableRepository.save(any(Table.class))).thenReturn(table);

        // When
        TableResponse response = tableService.createTable(createRequest);

        // Then
        assertNotNull(response);
        assertEquals(table.getId(), response.getId());
        assertEquals(table.getTableNumber(), response.getTableNumber());
        assertEquals(table.getCapacity(), response.getCapacity());

        verify(restaurantRepository).findById(1L);
        verify(tableRepository).save(any(Table.class));
    }

    @Test
    void createTable_RestaurantNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            tableService.createTable(createRequest);
        });

        assertTrue(exception.getMessage().contains("Restaurant"));
        verify(restaurantRepository).findById(1L);
        verify(tableRepository, never()).save(any(Table.class));
    }

    @Test
    void getTableById_TableExists_ReturnsTableResponse() {
        // Given
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));

        // When
        TableResponse response = tableService.getTableById(1L);

        // Then
        assertNotNull(response);
        assertEquals(table.getId(), response.getId());
        assertEquals(table.getTableNumber(), response.getTableNumber());
        assertEquals(table.getCapacity(), response.getCapacity());

        verify(tableRepository).findById(1L);
    }

    @Test
    void getTableById_TableNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(tableRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            tableService.getTableById(1L);
        });

        assertTrue(exception.getMessage().contains("Table"));
        verify(tableRepository).findById(1L);
    }

    @Test
    void getAllTables_ReturnsListOfTables() {
        // Given
        when(tableRepository.findAll()).thenReturn(Arrays.asList(table));

        // When
        List<TableResponse> response = tableService.getAllTables();

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(table.getId(), response.get(0).getId());
        assertEquals(table.getTableNumber(), response.get(0).getTableNumber());

        verify(tableRepository).findAll();
    }

    @Test
    void updateTableStatus_ValidStatus_Success() {
        // Given
        Table updatedTable = new Table();
        updatedTable.setId(1L);
        updatedTable.setTableNumber(1);
        updatedTable.setCapacity(4);
        updatedTable.setStatus(TableStatus.MAINTENANCE);
        updatedTable.setRestaurant(restaurant);

        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        when(tableRepository.save(any(Table.class))).thenReturn(updatedTable);

        // When
        TableResponse response = tableService.updateTableStatus(1L, TableStatus.MAINTENANCE);

        // Then
        assertNotNull(response);
        assertEquals(updatedTable.getId(), response.getId());
        assertEquals(updatedTable.getStatus(), response.getStatus());

        verify(tableRepository).findById(1L);
        verify(tableRepository).save(any(Table.class));
    }

    @Test
    void getRestaurantTables_ReturnsTablesForRestaurant() {
        // Given
        when(restaurantRepository.existsById(anyLong())).thenReturn(true);
        when(tableRepository.findByRestaurantId(anyLong())).thenReturn(Arrays.asList(table));

        // When
        List<TableResponse> response = tableService.getRestaurantTables(1L);

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(table.getId(), response.get(0).getId());

        verify(restaurantRepository).existsById(1L);
        verify(tableRepository).findByRestaurantId(1L);
    }

    @Test
    void deleteTable_TableExists_DeletesSuccessfully() {
        // Given
        when(tableRepository.existsById(anyLong())).thenReturn(true);
        when(reservationRepository.findByTableId(anyLong())).thenReturn(Arrays.asList());

        // When
        tableService.deleteTable(1L);

        // Then
        verify(tableRepository).existsById(1L);
        verify(reservationRepository).findByTableId(1L);
        verify(tableRepository).deleteById(1L);
    }

    @Test
    void deleteTable_TableNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(tableRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            tableService.deleteTable(1L);
        });

        assertTrue(exception.getMessage().contains("Table"));
        verify(tableRepository).existsById(1L);
        verify(tableRepository, never()).deleteById(anyLong());
    }
}