package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.response.RestaurantAvailabilityResponseDTO;
import com.restaurant.reservationapi.dto.response.RestaurantResponseDTO;
import com.restaurant.reservationapi.service.ReservationService;
import com.restaurant.reservationapi.service.RestaurantService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final ReservationService reservationService;

    @GetMapping
    public List<RestaurantResponseDTO> listRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantResponseDTO getRestaurant(@PathVariable Long id) {
        return restaurantService.getRestaurant(id);
    }

    @GetMapping("/{id}/availability")
    public RestaurantAvailabilityResponseDTO getAvailability(
            @PathVariable Long id,
            @RequestParam("reservationTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime reservationTime,
            @RequestParam("numGuests") int numGuests) {
        return reservationService.checkAvailability(id, reservationTime, numGuests);
    }
}
