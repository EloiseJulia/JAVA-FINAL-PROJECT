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
import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.UpdateRestaurantRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.exception.RestaurantNotFoundException;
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

    @Test
    void checkAvailability_insufficientTableCapacity_returnsNotAvailable() {
        Long restaurantId = 1L;
        Restaurant restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        RestaurantTable t1 = new RestaurantTable(1, 2, restaurant); // Capacity of 2
        t1.setId(10L);
        when(tableRepository.findByRestaurantId(restaurantId)).thenReturn(List.of(t1));
        when(reservationRepository.findByRestaurantTableIdAndReservationDate(eq(10L), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        AvailabilityRequest req = buildReq(LocalDate.now().plusDays(1), "12:00:00", "14:00:00", 4);
        AvailabilityResponse resp = restaurantService.checkAvailability(restaurantId, req);
        assertFalse(resp.getIsAvailable());
    }

    @Test
    void checkAvailability_restaurantNotFound_throwsRestaurantNotFoundException() {
        Long restaurantId = 1L;
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        AvailabilityRequest req = buildReq(LocalDate.now().plusDays(1), "12:00:00", "14:00:00", 4);
        assertThrows(RestaurantNotFoundException.class, () -> restaurantService.checkAvailability(restaurantId, req));
    }

    @Test
    void getAllRestaurants_success() {
        Restaurant r1 = new Restaurant("Restaurant 1", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        r1.setId(1L);
        Restaurant r2 = new Restaurant("Restaurant 2", null, "010-87654321", LocalTime.of(10, 0), LocalTime.of(23, 0));
        r2.setId(2L);

        when(restaurantRepository.findAll()).thenReturn(List.of(r1, r2));

        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        assertEquals(2, restaurants.size());
        assertEquals("Restaurant 1", restaurants.get(0).getName());
        assertEquals("Restaurant 2", restaurants.get(1).getName());
    }

    @Test
    void getRestaurantById_success() {
        Restaurant restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        Restaurant found = restaurantService.getRestaurantById(1L);
        assertEquals(1L, found.getId());
        assertEquals("Test R", found.getName());
    }

    @Test
    void getRestaurantById_notFound_throwsRestaurantNotFoundException() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class, () -> restaurantService.getRestaurantById(1L));
    }

    @Test
    void createRestaurant_success() {
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("New Restaurant");
        request.setPhone("010-12345678");
        request.setOpeningTime("09:00");
        request.setClosingTime("22:00");

        Restaurant restaurant = new Restaurant("New Restaurant", null, "010-12345678", LocalTime.of(9, 0),
                LocalTime.of(22, 0));
        restaurant.setId(1L);

        when(restaurantRepository.findByName("New Restaurant")).thenReturn(Optional.empty());
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        Restaurant created = restaurantService.createRestaurant(request);
        assertEquals("New Restaurant", created.getName());
        assertEquals("010-12345678", created.getPhone());
        assertEquals(LocalTime.of(9, 0), created.getOpeningTime());
        assertEquals(LocalTime.of(22, 0), created.getClosingTime());
    }

    @Test
    void createRestaurant_duplicateName_throwsInvalidReservationException() {
        CreateRestaurantRequest request = new CreateRestaurantRequest();
        request.setName("Existing Restaurant");
        request.setPhone("010-12345678");
        request.setOpeningTime("09:00");
        request.setClosingTime("22:00");

        Restaurant existing = new Restaurant("Existing Restaurant", null, "010-12345678", LocalTime.of(9, 0),
                LocalTime.of(22, 0));

        when(restaurantRepository.findByName("Existing Restaurant")).thenReturn(Optional.of(existing));

        assertThrows(InvalidReservationException.class, () -> restaurantService.createRestaurant(request));
    }

    @Test
    void updateRestaurant_success() {
        Restaurant existing = new Restaurant("Old Name", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        existing.setId(1L);

        UpdateRestaurantRequest request = new UpdateRestaurantRequest();
        request.setName("Updated Name");
        request.setPhone("010-87654321");

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        Restaurant updated = restaurantService.updateRestaurant(1L, request);
        assertEquals("Updated Name", updated.getName());
        assertEquals("010-87654321", updated.getPhone());
    }

    @Test
    void updateRestaurant_notFound_throwsRestaurantNotFoundException() {
        UpdateRestaurantRequest request = new UpdateRestaurantRequest();
        request.setName("Updated Name");

        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class, () -> restaurantService.updateRestaurant(1L, request));
    }

    @Test
    void deleteRestaurant_success() {
        when(restaurantRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> restaurantService.deleteRestaurant(1L));
        verify(restaurantRepository).deleteById(1L);
    }

    @Test
    void deleteRestaurant_notFound_throwsRestaurantNotFoundException() {
        when(restaurantRepository.existsById(1L)).thenReturn(false);

        assertThrows(RestaurantNotFoundException.class, () -> restaurantService.deleteRestaurant(1L));
    }
}