package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.repository.DiningTableRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public RestaurantResponse create(CreateRestaurantRequest req) {
        Restaurant r = new Restaurant();
        r.setName(req.getName());
        r.setAddress(req.getAddress());
        r.setPhone(req.getPhone());
        r.setOpeningTime(req.getOpeningTime());
        r.setClosingTime(req.getClosingTime());
        Restaurant saved = restaurantRepository.save(r);
        for (CreateRestaurantRequest.TableDefinition td : req.getTables()) {
            DiningTable t = new DiningTable();
            t.setTableNumber(td.getTableNumber());
            t.setCapacity(td.getCapacity());
            t.setRestaurant(saved);
            diningTableRepository.save(t);
        }
        return toResponse(restaurantRepository.findById(saved.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found")));
    }

    public List<RestaurantResponse> getAll() {
        return restaurantRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RestaurantResponse getById(Long id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        return toResponse(r);
    }

    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurant.getId());
        response.setRestaurantName(restaurant.getName());
        response.setDate(date.toString());

        List<AvailabilityResponse.TimeSlot> slots = generateTimeSlots(restaurant, date);
        response.setAvailableSlots(slots);
        return response;
    }

    private List<AvailabilityResponse.TimeSlot> generateTimeSlots(Restaurant restaurant, LocalDate date) {
        List<AvailabilityResponse.TimeSlot> slots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();

        while (currentTime.isBefore(restaurant.getClosingTime())) {
            AvailabilityResponse.TimeSlot slot = new AvailabilityResponse.TimeSlot();
            slot.setTime(currentTime);
            slot.setAvailableTables(getAvailableTablesForSlot(restaurant, date, currentTime));
            slots.add(slot);
            currentTime = currentTime.plusHours(2);
        }
        return slots;
    }

    private List<AvailabilityResponse.TableAvailability> getAvailableTablesForSlot(
            Restaurant restaurant, LocalDate date, LocalTime time) {
        List<DiningTable> allTables = diningTableRepository.findByRestaurant(restaurant);

        return allTables.stream()
                .filter(table -> isTableAvailable(table, date, time))
                .map(this::toTableAvailability)
                .collect(Collectors.toList());
    }

    private boolean isTableAvailable(DiningTable table, LocalDate date, LocalTime time) {
        List<Reservation> conflicts = reservationRepository.findConflicts(table, date, time);
        return conflicts.isEmpty();
    }

    private AvailabilityResponse.TableAvailability toTableAvailability(DiningTable table) {
        AvailabilityResponse.TableAvailability ta = new AvailabilityResponse.TableAvailability();
        ta.setTableId(table.getId());
        ta.setTableNumber(table.getTableNumber());
        ta.setCapacity(table.getCapacity());
        return ta;
    }

    private RestaurantResponse toResponse(Restaurant r) {
        RestaurantResponse resp = new RestaurantResponse();
        resp.setId(r.getId());
        resp.setName(r.getName());
        resp.setAddress(r.getAddress());
        resp.setPhone(r.getPhone());
        resp.setOpeningTime(r.getOpeningTime());
        resp.setClosingTime(r.getClosingTime());
        List<RestaurantResponse.TableInfo> tables = diningTableRepository.findByRestaurant(r).stream().map(t -> {
            RestaurantResponse.TableInfo info = new RestaurantResponse.TableInfo();
            info.setId(t.getId());
            info.setTableNumber(t.getTableNumber());
            info.setCapacity(t.getCapacity());
            return info;
        }).collect(Collectors.toList());
        resp.setTables(tables);
        return resp;
    }
}
