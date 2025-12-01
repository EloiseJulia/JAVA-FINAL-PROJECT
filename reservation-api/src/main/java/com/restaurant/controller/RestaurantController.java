package com.restaurant.controller;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.AvailabilitySlotResponse;
import com.restaurant.dto.response.DiningTableResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Restaurant;
import com.restaurant.service.RestaurantService;
import com.restaurant.service.model.AvailabilitySlot;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getAll() {
        return restaurantService
                .getAll()
                .stream()
                .map(restaurant -> toResponse(restaurant, List.of()))
                .toList();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getById(id);
        List<DiningTable> tables = restaurantService.getTables(id);
        return toResponse(restaurant, tables);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public RestaurantResponse create(
            @Valid @RequestBody CreateRestaurantRequest request
    ) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhone(request.phone());
        restaurant.setCity(request.city());
        restaurant.setOpeningTime(request.openingTime());
        restaurant.setClosingTime(request.closingTime());
        return toResponse(restaurantService.create(restaurant), List.of());
    }

    @GetMapping("/{id}/availability")
    public List<AvailabilitySlotResponse> getAvailability(
            @PathVariable Long id,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam(defaultValue = "1") int partySize
    ) {
        return restaurantService
                .getAvailability(id, date, partySize)
                .stream()
                .map(this::toAvailabilityResponse)
                .toList();
    }

    private RestaurantResponse toResponse(Restaurant restaurant, List<DiningTable> tables) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setCity(restaurant.getCity());
        response.setOpeningTime(restaurant.getOpeningTime().toString());
        response.setClosingTime(restaurant.getClosingTime().toString());
        response.setAverageRating(restaurant.getAverageRating());
        response.setTables(toTableResponses(tables));
        return response;
    }

    private List<DiningTableResponse> toTableResponses(List<DiningTable> tables) {
        return tables
                .stream()
                .map(table -> {
                    DiningTableResponse dto = new DiningTableResponse();
                    dto.setId(table.getId());
                    dto.setTableNumber(table.getTableNumber());
                    dto.setCapacity(table.getCapacity());
                    return dto;
                })
                .toList();
    }

    private AvailabilitySlotResponse toAvailabilityResponse(AvailabilitySlot slot) {
        AvailabilitySlotResponse response = new AvailabilitySlotResponse();
        response.setStartTime(slot.startTime().toString());
        response.setEndTime(slot.endTime().toString());
        response.setAvailableTableIds(slot.availableTableIds());
        return response;
    }
}


