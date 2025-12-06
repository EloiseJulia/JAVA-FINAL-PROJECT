package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AvailabilityServiceTest {

    @Mock
    private RestaurantTableRepository tableRepository;

    private AvailabilityService availabilityService;

    @BeforeEach
    void setUp() {
        availabilityService = new AvailabilityService(tableRepository);
    }

    @Test
    void findAvailableTables_noConflict_returnsTable() {
        RestaurantTable table = new RestaurantTable();
        table.setId(1L);
        table.setCapacity(4);
        table.setTableNumber("T1");

        Reservation past = new Reservation();
        past.setStartTime(LocalDateTime.now().minusDays(2));
        past.setEndTime(LocalDateTime.now().minusDays(2).plusHours(2));
        past.setStatus(Reservation.Status.COMPLETED);
        table.getReservations().add(past);

        when(tableRepository.findByRestaurantId(10L)).thenReturn(Collections.singletonList(table));

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);

        List<RestaurantTable> avail = availabilityService.findAvailableTables(10L, start, end);
        assertNotNull(avail);
        assertEquals(1, avail.size());
        assertEquals(table.getId(), avail.get(0).getId());
    }

    @Test
    void findAvailableTables_withConflict_excludesTable() {
        RestaurantTable table = new RestaurantTable();
        table.setId(2L);
        table.setCapacity(2);
        table.setTableNumber("T2");

        Reservation overlapping = new Reservation();
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0);
        overlapping.setStartTime(start);
        overlapping.setEndTime(start.plusHours(2));
        overlapping.setStatus(Reservation.Status.CONFIRMED);
        table.getReservations().add(overlapping);

        when(tableRepository.findByRestaurantId(11L)).thenReturn(Collections.singletonList(table));

        // query overlaps the existing confirmed reservation
        List<RestaurantTable> avail = availabilityService.findAvailableTables(11L, start.plusMinutes(30),
                start.plusHours(1).plusMinutes(30));
        assertNotNull(avail);
        assertTrue(avail.isEmpty());
    }

    @Test
    void pickTablesForGuests_greedySelection_succeedsOrFails() {
        RestaurantTable t1 = new RestaurantTable();
        t1.setId(1L);
        t1.setCapacity(2);
        t1.setTableNumber("A");

        RestaurantTable t2 = new RestaurantTable();
        t2.setId(2L);
        t2.setCapacity(4);
        t2.setTableNumber("B");

        RestaurantTable t3 = new RestaurantTable();
        t3.setId(3L);
        t3.setCapacity(6);
        t3.setTableNumber("C");

        List<RestaurantTable> available = new ArrayList<>();
        available.add(t1);
        available.add(t2);
        available.add(t3);

        // need 5 guests -> should pick 6-capacity table first (greedy)
        List<RestaurantTable> chosen = availabilityService.pickTablesForGuests(available, 5);
        assertFalse(chosen.isEmpty());
        int total = chosen.stream().mapToInt(RestaurantTable::getCapacity).sum();
        assertTrue(total >= 5);

        // need 20 guests -> impossible
        List<RestaurantTable> fail = availabilityService.pickTablesForGuests(available, 20);
        assertTrue(fail.isEmpty());
    }
}
