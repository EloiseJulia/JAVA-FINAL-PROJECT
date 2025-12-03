package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateDiningTableRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.stream.Collectors;
import java.util.Arrays;
import com.restaurant.reservation_api.model.ReservationStatus;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, DiningTableRepository diningTableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
    }

    public List<Restaurant> getAll() {
        return restaurantRepository.findAll();
    }

    public Restaurant getById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    @Transactional
    public Restaurant create(CreateRestaurantRequest req) {
        Restaurant r = new Restaurant();
        r.setName(req.getName());
        r.setAddress(req.getAddress());
        r.setPhone(req.getPhone());
        r.setOpenTime(req.getOpenTime());
        r.setCloseTime(req.getCloseTime());
        return restaurantRepository.save(r);
    }

    @Transactional
    public DiningTable addTable(Long restaurantId, CreateDiningTableRequest req) {
        Restaurant r = getById(restaurantId);
        DiningTable t = new DiningTable();
        t.setRestaurant(r);
        t.setTableNumber(req.getTableNumber());
        t.setCapacity(req.getCapacity());
        return diningTableRepository.save(t);
    }

    /**
     * Find available tables for given date and optional time.
     * If time is provided, treat it as a 2-hour slot and exclude tables with
     * conflicting reservations.
     * If time is null, return all tables of the restaurant.
     */
    public List<DiningTable> findAvailableTables(Long restaurantId, LocalDate date, LocalTime time, int slotHours,
            ReservationRepository reservationRepository) {
        Restaurant restaurant = getById(restaurantId);
        List<DiningTable> tables = diningTableRepository.findByRestaurant(restaurant);
        // 不指定时间：过滤掉当天已有活动预订(PENDING/CONFIRMED)的桌子
        if (time == null) {
            return tables.stream().filter(t -> reservationRepository
                    .findByTableAndStatusIn(t, Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED))
                    .stream().noneMatch(r -> r.getReservationTime().toLocalDate().isEqual(date)))
                    .collect(Collectors.toList());
        }

        // 指定时间：判断该 2 小时时段是否与任何活动预订重叠
        if (time.isBefore(restaurant.getOpenTime()) || time.isAfter(restaurant.getCloseTime())) {
            return List.of();
        }
        LocalDateTime newStart = LocalDateTime.of(date, time);
        LocalDateTime newEnd = newStart.plusHours(slotHours);
        return tables.stream().filter(t -> {
            return reservationRepository.findByTableAndStatusIn(t,
                    Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)).stream().noneMatch(r -> {
                        LocalDateTime existingStart = r.getReservationTime();
                        LocalDateTime existingEnd = existingStart.plusHours(slotHours);
                        return existingStart.isBefore(newEnd) && existingEnd.isAfter(newStart);
                    });
        }).collect(Collectors.toList());
    }
}
