package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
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
    public Restaurant create(String name, String address, String phone, LocalTime openTime, LocalTime closeTime) {
        Restaurant r = new Restaurant();
        r.setName(name);
        r.setAddress(address);
        r.setPhone(phone);
        r.setOpenTime(openTime);
        r.setCloseTime(closeTime);
        return restaurantRepository.save(r);
    }

    @Transactional
    public DiningTable addTable(Long restaurantId, int tableNumber, String name, int capacity) {
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        DiningTable t = new DiningTable();
        t.setTableNumber(tableNumber);
        t.setName(name);
        t.setCapacity(capacity);
        t.setRestaurant(r);
        return diningTableRepository.save(t);
    }

    public List<DiningTable> findAvailableTables(Long restaurantId, LocalDate date, LocalTime desiredStart,
            int slotHours) {
        if (slotHours < 1) {
            throw new IllegalArgumentException("slotHours must be at least 1");
        }
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        LocalDateTime newStart = LocalDateTime.of(date, desiredStart);
        LocalDateTime newEnd = newStart.plusHours(slotHours);
        if (desiredStart.isBefore(r.getOpenTime()) || newEnd.toLocalTime().isAfter(r.getCloseTime())) {
            throw new IllegalArgumentException("outside opening hours");
        }
        List<ReservationStatus> active = Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

        return r.getTables().stream().filter(t -> {
            List<Reservation> existing = reservationRepository.findByTableAndStatusIn(t, active);
            boolean conflict = existing.stream().anyMatch(res -> {
                LocalDateTime s = res.getReservationTime();
                LocalDateTime e = s.plusHours(slotHours);
                return s.toLocalDate().equals(date) && s.isBefore(newEnd) && e.isAfter(newStart);
            });
            return !conflict;
        }).collect(Collectors.toList());
    }
}
