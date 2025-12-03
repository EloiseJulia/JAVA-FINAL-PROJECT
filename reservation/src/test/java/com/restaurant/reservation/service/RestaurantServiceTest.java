package com.restaurant.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import com.restaurant.reservation.dto.response.AvailabilitySlotResponse;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private RestaurantTableRepository restaurantTableRepository;
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    @Test
    void availabilityFiltersOutBookedTables() {
        Restaurant restaurant = buildRestaurant();
        RestaurantTable t1 = buildTable(1L, "T1", 4, restaurant);
        RestaurantTable t2 = buildTable(2L, "T2", 2, restaurant);
        LocalDate date = LocalDate.now().plusDays(1);
        Reservation existing = new Reservation();
        existing.setStartTime(LocalTime.of(13, 0));
        existing.setStatus(ReservationStatus.CONFIRMED);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(List.of(t1, t2));
        when(reservationRepository.findByRestaurantTableIdAndReservationDateAndStatusIn(
            anyLong(),
            any(LocalDate.class),
            any()))
            .thenReturn(List.of())
            .thenReturn(List.of()); // default
        when(reservationRepository.findByRestaurantTableIdAndReservationDateAndStatusIn(
            1L,
            date,
            List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)))
            .thenReturn(List.of(existing));
        when(reservationRepository.findByRestaurantTableIdAndReservationDateAndStatusIn(
            2L,
            date,
            List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)))
            .thenReturn(List.of());

        List<AvailabilitySlotResponse> slots = restaurantService.getAvailability(1L, date, LocalTime.of(13, 0));

        assertThat(slots).hasSize(1);
        assertThat(slots.get(0).getTableId()).isEqualTo(2L);
        assertThat(slots.get(0).isAvailable()).isTrue();
    }

    @Test
    void availabilityFailsOutsideBusinessHours() {
        Restaurant restaurant = buildRestaurant();
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> restaurantService.getAvailability(1L, LocalDate.now().plusDays(1), LocalTime.of(23, 0)));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    private Restaurant buildRestaurant() {
        Restaurant r = new Restaurant();
        r.setName("Demo");
        r.setAddress("Addr");
        r.setPhone("123");
        r.setOpenTime(LocalTime.of(10, 0));
        r.setCloseTime(LocalTime.of(22, 0));
        return r;
    }

    private RestaurantTable buildTable(Long id, String number, int capacity, Restaurant restaurant) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(number);
        table.setCapacity(capacity);
        table.setRestaurant(restaurant);
        ReflectionTestUtils.setField(table, "id", id);
        return table;
    }
}
