package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.response.RestaurantAvailabilityResponseDTO;
import com.restaurant.reservationapi.dto.response.RestaurantResponseDTO;
import com.restaurant.reservationapi.service.ReservationService;
import com.restaurant.reservationapi.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Restaurants", description = "Restaurant management APIs")
@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final ReservationService reservationService;

    @Operation(summary = "Get all restaurants", description = "Retrieve a list of all restaurants with their tables")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved restaurants")
    @GetMapping
    public List<RestaurantResponseDTO> listRestaurants(
            @Parameter(description = "Optional city filter (case-insensitive)", example = "Xi'an")
            @RequestParam(value = "city", required = false) String city) {
        return restaurantService.getAllRestaurants(city);
    }

    @Operation(summary = "Get restaurant by ID", description = "Retrieve detailed information about a specific restaurant including all its tables")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurant found"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping("/{id}")
    public RestaurantResponseDTO getRestaurant(
            @Parameter(description = "Restaurant ID", required = true, example = "1")
            @PathVariable Long id) {
        return restaurantService.getRestaurant(id);
    }

    @Operation(
            summary = "Check table availability",
            description = "Check which tables are available for a specific time slot and number of guests. " +
                    "Returns only tables that meet capacity requirements and have no conflicting reservations."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Availability check completed"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found"),
            @ApiResponse(responseCode = "400", description = "Invalid reservation time or number of guests"),
            @ApiResponse(responseCode = "409", description = "Reservation time outside operating hours or in the past")
    })
    @GetMapping("/{id}/availability")
    public RestaurantAvailabilityResponseDTO getAvailability(
            @Parameter(description = "Restaurant ID", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Reservation time in ISO format (e.g., 2025-12-10T19:00:00)", required = true, example = "2025-12-10T19:00:00")
            @RequestParam("reservationTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime reservationTime,
            @Parameter(description = "Number of guests", required = true, example = "2")
            @RequestParam("numGuests") int numGuests) {
        return reservationService.checkAvailability(id, reservationTime, numGuests);
    }
}
