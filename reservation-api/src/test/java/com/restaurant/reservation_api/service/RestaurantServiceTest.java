package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantOpeningHours;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantOpeningHoursRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @Mock
    private RestaurantOpeningHoursRepository openingHoursRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant r;

    @BeforeEach
    void setUp() {
        r = new Restaurant("Sushi", "Somewhere", "+1111111", "Great");
        r.setId(7L);
        r.setCreatedAt(LocalDateTime.now());
        r.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createRestaurant_returnsDto() {
        when(restaurantRepository.save(r)).thenReturn(r);
        RestaurantResponse resp = restaurantService.createRestaurant(r);
        assertNotNull(resp);
        assertEquals(r.getName(), resp.getName());
    }

    @Test
    void findById_mapsTablesAndOpeningHours() {
        RestaurantTable t = new RestaurantTable();
        t.setId(11L);
        t.setCapacity(4);
        t.setTableNumber("T1");

        RestaurantOpeningHours h = new RestaurantOpeningHours();
        h.setId(21L);
        h.setOpenTime(LocalTime.of(11, 0));
        h.setCloseTime(LocalTime.of(22, 0));
        h.setIsHoliday(false);
        h.setDayOfWeek(java.time.DayOfWeek.MONDAY);

        when(restaurantRepository.findById(7L)).thenReturn(Optional.of(r));
        when(openingHoursRepository.findByRestaurantId(7L)).thenReturn(Arrays.asList(h));
        when(tableRepository.findByRestaurantId(7L)).thenReturn(Arrays.asList(t));

        Optional<RestaurantResponse> maybe = restaurantService.findById(7L);
        assertTrue(maybe.isPresent());
        RestaurantResponse resp = maybe.get();
        assertNotNull(resp.getTables());
        assertEquals(1, resp.getTables().size());
        assertNotNull(resp.getOpeningHours());
        assertEquals(1, resp.getOpeningHours().size());
    }

    @Test
    void listTables_returnsTableInfos() {
        RestaurantTable t1 = new RestaurantTable();
        t1.setId(1L);
        t1.setTableNumber("A");
        t1.setCapacity(2);
        when(tableRepository.findByRestaurantId(7L)).thenReturn(Arrays.asList(t1));

        List<RestaurantResponse.TableInfo> tables = restaurantService.listTables(7L);
        assertEquals(1, tables.size());
        assertEquals("A", tables.get(0).getTableNumber());
    }

    @Test
    void findById_notFound_returnsEmpty() {
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<RestaurantResponse> result = restaurantService.findById(999L);
        assertTrue(result.isEmpty());
    }

    @Test
    void listTables_noTables_returnsEmptyList() {
        when(tableRepository.findByRestaurantId(999L)).thenReturn(Collections.emptyList());

        List<RestaurantResponse.TableInfo> tables = restaurantService.listTables(999L);
        assertTrue(tables.isEmpty());
    }

    @Test
    void searchByName_noMatch_returnsEmptyList() {
        when(restaurantRepository.findByNameContainingIgnoreCase("NonExistent")).thenReturn(Collections.emptyList());

        List<RestaurantResponse> results = restaurantService.searchByName("NonExistent");
        assertTrue(results.isEmpty());
    }
}
