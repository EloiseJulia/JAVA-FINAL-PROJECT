package com.restaurant.service;

import com.restaurant.dto.RestaurantCreateRequest;
import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.SuggestionResponse;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    @Test
    void createRestaurant_Success() {
        RestaurantCreateRequest request = new RestaurantCreateRequest(
                "Test Rest", "123 St", "555-0000",
                LocalTime.of(10, 0), LocalTime.of(22, 0),
                Collections.emptyList()
        );

        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> {
            Restaurant r = inv.getArgument(0);
            ReflectionTestUtils.setField(r, "id", 1L);
            return r;
        });

        RestaurantResponse response = restaurantService.createRestaurant(request);
        assertNotNull(response);
        assertEquals("Test Rest", response.name());
    }

    @Test
    void getSuggestions_ShouldSortByProximityToPreferredTime() {
        // Given
        Restaurant restaurant = new Restaurant();
        ReflectionTestUtils.setField(restaurant, "id", 1L);
        restaurant.setOpenTime(LocalTime.of(17, 0)); // 5 PM
        restaurant.setCloseTime(LocalTime.of(22, 0)); // 10 PM
        
        RestaurantTable table = new RestaurantTable();
        table.setCapacity(4);
        ReflectionTestUtils.setField(table, "id", 1L);
        restaurant.addTable(table);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByTableIdAndReservationDate(any(), any()))
                .thenReturn(Collections.emptyList()); // All slots free

        // When: User prefers 19:30 (7:30 PM)
        LocalTime preferredTime = LocalTime.of(19, 30);
        SuggestionResponse response = restaurantService.getSuggestions(1L, LocalDate.now(), 2, preferredTime);

        // Then: Should prioritize 19:00 and 20:00 over 17:00
        List<LocalTime> suggestions = response.suggestedTimes();
        assertFalse(suggestions.isEmpty());
        
        // The closest slots to 19:30 are 19:00 and 20:00 (30 mins diff)
        // 18:00 is 90 mins away, 17:00 is 150 mins away
        
        // Check that the first suggestion is one of the closest ones
        LocalTime topSuggestion = suggestions.get(0);
        boolean isClose = topSuggestion.equals(LocalTime.of(19, 0)) || topSuggestion.equals(LocalTime.of(20, 0));
        assert(isClose);
    }
}

