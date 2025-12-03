package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.CreateDiningTableRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.service.RestaurantService;
import com.restaurant.reservation_api.repository.ReservationRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;
    private final ReservationRepository reservationRepository;

    public RestaurantController(RestaurantService restaurantService, ReservationRepository reservationRepository) {
        this.restaurantService = restaurantService;
        this.reservationRepository = reservationRepository;
    }

    @GetMapping
    public List<RestaurantResponse> getAll() {
        return restaurantService.getAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public RestaurantResponse getById(@PathVariable Long id) {
        return toResponse(restaurantService.getById(id));
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody CreateRestaurantRequest req) {
        Restaurant r = restaurantService.create(req);
        return ResponseEntity.status(201).body(toResponse(r));
    }

    @PostMapping("/{id}/tables")
    public ResponseEntity<RestaurantResponse.TableSummary> addTable(@PathVariable Long id,
            @Valid @RequestBody CreateDiningTableRequest req) {
        DiningTable t = restaurantService.addTable(id, req);
        RestaurantResponse.TableSummary summary = new RestaurantResponse.TableSummary();
        summary.setId(t.getId());
        summary.setTableNumber(t.getTableNumber());
        summary.setCapacity(t.getCapacity());
        return ResponseEntity.status(201).body(summary);
    }

    private RestaurantResponse toResponse(Restaurant r) {
        RestaurantResponse resp = new RestaurantResponse();
        resp.setId(r.getId());
        resp.setName(r.getName());
        resp.setAddress(r.getAddress());
        resp.setPhone(r.getPhone());
        resp.setOpenTime(r.getOpenTime());
        resp.setCloseTime(r.getCloseTime());
        List<RestaurantResponse.TableSummary> tables = r.getTables().stream().map(t -> {
            RestaurantResponse.TableSummary s = new RestaurantResponse.TableSummary();
            s.setId(t.getId());
            s.setTableNumber(t.getTableNumber());
            s.setCapacity(t.getCapacity());
            return s;
        }).collect(Collectors.toList());
        resp.setTables(tables);
        return resp;
    }

    @GetMapping("/{id}/availability")
    public List<RestaurantResponse.TableSummary> availability(
            @PathVariable Long id,
            @RequestParam("date") String dateStr,
            @RequestParam(value = "time", required = false) String timeStr) {
        java.time.LocalDate date = java.time.LocalDate.parse(dateStr);
        java.time.LocalTime time = timeStr == null ? null : java.time.LocalTime.parse(timeStr);
        List<DiningTable> available = restaurantService.findAvailableTables(id, date, time,
                com.restaurant.reservation_api.service.ReservationService.DEFAULT_SLOT_HOURS, reservationRepository);
        return available.stream().map(t -> {
            RestaurantResponse.TableSummary s = new RestaurantResponse.TableSummary();
            s.setId(t.getId());
            s.setTableNumber(t.getTableNumber());
            s.setCapacity(t.getCapacity());
            return s;
        }).collect(java.util.stream.Collectors.toList());
    }
}
