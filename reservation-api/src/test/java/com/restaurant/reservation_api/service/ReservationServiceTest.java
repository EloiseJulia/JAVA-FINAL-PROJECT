package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ReservationConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantOpeningHoursRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private RestaurantOpeningHoursRepository openingHoursRepository;
    @Mock
    private AvailabilityService availabilityService;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        customer = new Customer("Alice", "alice@example.com", "+123456789");
        customer.setId(100L);

        restaurant = new Restaurant("R1", "Addr", "+1987654321", "Nice place");
        restaurant.setId(200L);
    }

    @Test
    void createReservation_happyPath_returnsDto() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(2);

        CreateReservationRequest req = new CreateReservationRequest(customer.getId(), restaurant.getId(), start, end, 4,
                null);

        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(restaurant.getId())).thenReturn(Optional.of(restaurant));

        RestaurantTable t = new RestaurantTable();
        t.setId(10L);
        t.setCapacity(4);
        List<RestaurantTable> available = new ArrayList<>();
        available.add(t);

        when(availabilityService.findAvailableTables(restaurant.getId(), start, end)).thenReturn(available);
        when(availabilityService.pickTablesForGuests(available, 4)).thenReturn(available);

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(500L);
            return r;
        });

        ReservationResponse resp = reservationService.createReservation(req);
        assertNotNull(resp);
        assertEquals(4, resp.getNumberOfGuests());
        assertNotNull(resp.getTables());
        assertEquals(1, resp.getTables().size());
        assertEquals(customer.getId(), resp.getCustomer().getId());
        assertEquals(restaurant.getId(), resp.getRestaurant().getId());
    }

    @Test
    void createReservation_noAvailableTables_throws() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = start.plusHours(2);
        CreateReservationRequest req = new CreateReservationRequest(customer.getId(), restaurant.getId(), start, end, 6,
                null);

        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(restaurant.getId())).thenReturn(Optional.of(restaurant));

        when(availabilityService.findAvailableTables(restaurant.getId(), start, end)).thenReturn(new ArrayList<>());
        when(availabilityService.pickTablesForGuests(new ArrayList<>(), 6)).thenReturn(new ArrayList<>());

        assertThrows(ReservationConflictException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void cancelReservation_changesStatusToCancelled() {
        Reservation r = new Reservation();
        r.setId(888L);
        r.setStatus(Reservation.Status.PENDING);

        when(reservationRepository.findById(888L)).thenReturn(Optional.of(r));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse resp = reservationService.cancelReservation(888L);
        assertNotNull(resp);
        assertEquals(Reservation.Status.CANCELLED.name(), resp.getStatus());
    }

    @Test
    void createReservation_customerNotFound_throws() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);
        CreateReservationRequest req = new CreateReservationRequest(999L, restaurant.getId(), start, end, 2, null);

        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_restaurantNotFound_throws() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);
        CreateReservationRequest req = new CreateReservationRequest(customer.getId(), 999L, start, end, 2, null);

        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_invalidDuration_throws() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusMinutes(15); // Less than 30 minutes
        CreateReservationRequest req = new CreateReservationRequest(customer.getId(), restaurant.getId(), start, end, 2,
                null);

        assertThrows(ValidationException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void cancelReservation_notFound_throws() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.cancelReservation(999L));
    }

    @Test
    void cancelReservation_alreadyCancelled_throws() {
        Reservation r = new Reservation();
        r.setId(888L);
        r.setStatus(Reservation.Status.CANCELLED);

        when(reservationRepository.findById(888L)).thenReturn(Optional.of(r));

        assertThrows(ValidationException.class, () -> reservationService.cancelReservation(888L));
    }
}
