package com.restaurant.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restaurant.dto.request.AvailabilityRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.model.Reservation;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;

@ExtendWith(MockitoExtension.class)
public class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private TableRepository tableRepository;
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private AvailabilityRequest buildReq(LocalDate date, String start, String end, int guests) {
        AvailabilityRequest req = new AvailabilityRequest();
        req.setReservationDate(date);
        req.setStartTime(LocalTime.parse(start));
        req.setEndTime(LocalTime.parse(end));
        req.setNumberOfGuests(guests);
        return req;
    }

    @Test
    void checkAvailability_success_hasAvailableTables() {
        Long restaurantId = 1L;
        Restaurant restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        RestaurantTable t1 = new RestaurantTable(1, 4, restaurant);
        t1.setId(10L);
        when(tableRepository.findByRestaurantId(restaurantId)).thenReturn(List.of(t1));
        when(reservationRepository.findByRestaurantTableIdAndReservationDate(eq(10L), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        AvailabilityRequest req = buildReq(LocalDate.now().plusDays(1), "12:00:00", "14:00:00", 4);
        AvailabilityResponse resp = restaurantService.checkAvailability(restaurantId, req);
        assertTrue(resp.getIsAvailable());
        assertEquals(restaurantId, resp.getRestaurantId());
        assertEquals(LocalTime.parse("12:00:00"), resp.getStartTime());
    }

    @Test
    void checkAvailability_outsideOperatingHours_throwsInvalidReservationException() {
        Long restaurantId = 1L;
        Restaurant restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        AvailabilityRequest req = buildReq(LocalDate.now().plusDays(1), "08:00:00", "10:00:00", 4);
        assertThrows(InvalidReservationException.class, () -> restaurantService.checkAvailability(restaurantId, req));
    }

    @Test
    void checkAvailability_pastDate_throwsInvalidReservationException() {
        Long restaurantId = 1L;
        Restaurant restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        AvailabilityRequest req = buildReq(LocalDate.now().minusDays(1), "12:00:00", "14:00:00", 4);
        assertThrows(InvalidReservationException.class, () -> restaurantService.checkAvailability(restaurantId, req));
    }

    @Test
    void checkAvailability_conflict_noAvailableTables() {
        Long restaurantId = 1L;
        Restaurant restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        RestaurantTable t1 = new RestaurantTable(1, 4, restaurant);
        t1.setId(10L);
        when(tableRepository.findByRestaurantId(restaurantId)).thenReturn(List.of(t1));

        Reservation existing = new Reservation();
        existing.setStartTime(LocalTime.parse("12:00:00"));
        existing.setEndTime(LocalTime.parse("14:00:00"));
        when(reservationRepository.findByRestaurantTableIdAndReservationDate(eq(10L), any(LocalDate.class)))
                .thenReturn(List.of(existing));

        AvailabilityRequest req = buildReq(LocalDate.now().plusDays(1), "12:00:00", "14:00:00", 4);
        AvailabilityResponse resp = restaurantService.checkAvailability(restaurantId, req);
        assertFalse(resp.getIsAvailable());
    }
}
