package com.restaurant.reservation_api.web;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.domain.OpeningHours;
import com.restaurant.reservation_api.domain.Restaurant;
import com.restaurant.reservation_api.model.dto.AvailabilitySlotView;
import com.restaurant.reservation_api.model.dto.DiningTableView;
import com.restaurant.reservation_api.model.dto.RestaurantView;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    private static final long SLOT_MINUTES = 120L;

    public RestaurantController(RestaurantRepository restaurantRepository, ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    @GetMapping
    public List<RestaurantView> list() {
        return restaurantRepository.findAll().stream().map(this::toView).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public RestaurantView get(@PathVariable Long id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new com.restaurant.reservation_api.exception.ResourceNotFoundException("Restaurant not found"));
        return toView(r);
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<AvailabilitySlotView>> availability(
            @PathVariable Long id,
            @RequestParam LocalDate date,
            @RequestParam(required = false) Integer partySize) {

        Restaurant r = restaurantRepository.findById(id)
            .orElseThrow(() -> new com.restaurant.reservation_api.exception.ResourceNotFoundException("Restaurant not found"));
        // build slots
        // filter hours by day
        // for each interval: create fixed slots and slide window
        // for each slot: compute available tables (no overlap)
        // return AvailabilitySlotView list
        DayOfWeek dow = date.getDayOfWeek();

        List<OpeningHours> hours = r.getOpeningHours().stream().filter(h -> h.getWeekDay() == dow).toList();
        List<AvailabilitySlotView> slots = new ArrayList<>();
        for (OpeningHours h : hours) {
            LocalTime start = h.getOpenTime();
            while (!start.plus(SLOT_MINUTES, ChronoUnit.MINUTES).isAfter(h.getCloseTime())) {
                LocalTime end = start.plus(SLOT_MINUTES, ChronoUnit.MINUTES);
                final LocalTime slotStart = start;
                final LocalTime slotEnd = end;
                List<Long> available = r.getTables().stream()
                    .filter(t -> partySize == null || t.getCapacity() >= partySize)
                    .filter(t -> reservationRepository.findOverlappingReservations(t.getId(), date, slotStart, slotEnd).isEmpty())
                    .map(t -> t.getId())
                    .collect(Collectors.toList());
                slots.add(new AvailabilitySlotView(start, end, available.size(), available));
                start = start.plusMinutes(60); // slide window 1 hour to provide finer granularity
            }
        }

        return ResponseEntity.ok(slots);
    }

    private RestaurantView toView(Restaurant r) {
        List<DiningTableView> tables = r.getTables().stream()
                .map(t -> new DiningTableView(t.getId(), t.getName(), t.getCapacity()))
                .collect(Collectors.toList());
        return new RestaurantView(r.getId(), r.getName(), r.getAddress(), r.getPhone(), r.getDescription(), tables);
    }
}
