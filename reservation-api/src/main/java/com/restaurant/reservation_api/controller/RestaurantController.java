package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import com.restaurant.reservation_api.service.RestaurantService;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantController(RestaurantService restaurantService, TableRepository tableRepository,
            ReservationRepository reservationRepository) {
        this.restaurantService = restaurantService;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    @GetMapping
    public List<RestaurantResponse> all() {
        return restaurantService.findAll().stream().map(restaurant -> restaurantService.findDetail(restaurant.getId()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public RestaurantResponse detail(@PathVariable Long id) {
        return restaurantService.findDetail(id);
    }

    @GetMapping("/{id}/availability")
    public List<TableResponse> availability(@PathVariable Long id,
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start) {
        List<TableEntity> tables = tableRepository.findByRestaurantId(id);
        return tables.stream()
                .filter(table -> reservationRepository.findConflicting(table.getId(), start, start.plusHours(2))
                        .isEmpty())
                .map(table -> new TableResponse(table.getId(), table.getName(), table.getCapacity()))
                .collect(Collectors.toList());
    }

    @PostMapping
    public RestaurantResponse create(@RequestBody CreateRestaurantRequest restaurantRequest) {
        return restaurantService.create(restaurantRequest);
    }
}
